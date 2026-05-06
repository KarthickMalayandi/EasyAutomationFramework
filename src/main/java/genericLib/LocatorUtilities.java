package genericLib;

import java.io.FileInputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;

public class LocatorUtilities {

    /**
     * Reads all locators for the given element from the Excel sheet,
     * sorted by their Priority column (ascending = highest priority first).
     *
     * Root cause fixed: currentSno kept running past the matched group,
     * ending up as the LAST sno in the sheet (e.g. "7") for every element.
     * Fix: lock matchedSno at the first matching row and break when group ends.
     *
     * Returned map keys:
     *   "sheetName", "sno", "eleName", "eleType"  → String metadata
     *   "loc1", "loc2", ...                        → By locators in priority order
     */
    public static Map<String, Object> getElementLocators(
            String filePath,
            String sheetName,
            String inputEleName,
            String inputEleType) {

        Map<Integer, By> tempMap = new TreeMap<>();
        Map<String, Object> result = new LinkedHashMap<>();

        String currentEleName = "";
        String currentEleType = "";
        String currentSno     = "";

        // FIX: locked the moment we first match — never overwritten by later rows
        String  matchedSno  = "";
        boolean insideMatch = false;

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook   = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                System.err.println("[LocatorUtilities] Sheet not found: " + sheetName);
                return result;
            }

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header

                // Column 0: SNO
                String snoCellValue = "";
                Cell snoCell = row.getCell(0);
                if (snoCell != null) {
                    snoCellValue = (snoCell.getCellType() == CellType.NUMERIC)
                            ? String.valueOf((int) snoCell.getNumericCellValue())
                            : snoCell.toString().trim();
                }

                String eleNameCell = getCellValue(row.getCell(1)).trim();
                String eleTypeCell = getCellValue(row.getCell(2)).trim();

                // Carry forward for merged/blank cells
                if (!snoCellValue.isEmpty()) currentSno     = snoCellValue;
                if (!eleNameCell.isEmpty())  currentEleName = eleNameCell;
                if (!eleTypeCell.isEmpty())  currentEleType = eleTypeCell;

                boolean rowMatches = inputEleName.equalsIgnoreCase(currentEleName)
                        && inputEleType.equalsIgnoreCase(currentEleType);

                // Once inside the group, stop as soon as the element changes
                if (insideMatch && !rowMatches) break;

                if (!rowMatches) continue;

                // First matching row: lock SNO here — do not let it drift
                if (!insideMatch) {
                    matchedSno  = currentSno;
                    insideMatch = true;
                }

                // Column 3: LocType, Column 4: LocValue, Column 5: Priority
                String locType  = getCellValue(row.getCell(3)).trim();
                String locValue = getCellValue(row.getCell(4)).trim();
                if (locType.isEmpty() || locValue.isEmpty()) continue;

                // Guard: strip priority digit that leaked into LocValue cell
                locValue = sanitizeLocatorValue(locValue);
                if (locValue.isEmpty()) continue;

                Cell priorityCell = row.getCell(5);
                int  priority     = getPriority(priorityCell);

                // Avoid duplicate priority keys
                while (tempMap.containsKey(priority)) priority++;

                tempMap.put(priority, getBy(locType, locValue));
            }

            // Store metadata — use matchedSno (locked), not currentSno (drifted)
            result.put("sheetName", sheetName);
            result.put("sno",       matchedSno);
            result.put("eleName",   inputEleName);
            result.put("eleType",   inputEleType);

            int index = 1;
            for (By loc : tempMap.values()) {
                result.put("loc" + index++, loc);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    // -------------------------------------------------------------------------

    /**
     * Strips a stray trailing digit that leaked from the Priority column
     * into the LocValue cell (e.g. "//div[@id='x']1" → "//div[@id='x']").
     * Safe: only strips when digit follows ] or quote — so "//div[2]" is untouched.
     */
    private static String sanitizeLocatorValue(String value) {
        if (value == null) return "";
        if (value.matches(".*[\\]'\"]\\d+$")) {
            String cleaned = value.replaceAll("\\d+$", "");
            System.out.println("[LocatorUtilities] WARNING: Stripped leaked priority digit.");
            System.out.println("  Before: " + value);
            System.out.println("  After : " + cleaned);
            return cleaned;
        }
        return value;
    }

    private static int getPriority(Cell cell) {
        if (cell == null) return 999;
        try {
            if (cell.getCellType() == CellType.NUMERIC)
                return (int) cell.getNumericCellValue();
            if (cell.getCellType() == CellType.STRING) {
                String v = cell.getStringCellValue().trim();
                return v.isEmpty() ? 999 : Integer.parseInt(v);
            }
        } catch (Exception ignored) {}
        return 999;
    }

    private static By getBy(String type, String value) {
        switch (type.toLowerCase()) {
            case "xpath":           return By.xpath(value);
            case "id":              return By.id(value);
            case "name":            return By.name(value);
            case "css":
            case "cssselector":     return By.cssSelector(value);
            case "classname":       return By.className(value);
            case "tagname":         return By.tagName(value);
            case "linktext":        return By.linkText(value);
            case "partiallinktext": return By.partialLinkText(value);
            default:
                throw new IllegalArgumentException("Unsupported locator type: " + type);
        }
    }

    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING)
            return cell.getStringCellValue();
        if (cell.getCellType() == CellType.NUMERIC)
            return String.valueOf((int) cell.getNumericCellValue());
        return "";
    }
}