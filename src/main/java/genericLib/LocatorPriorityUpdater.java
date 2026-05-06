package genericLib;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * LocatorPriorityUpdater
 * ======================
 * After a test run, call updateExcel() once to rewrite Priority values
 * based on what ElementFinder recorded:
 *
 *   - Winning locator       → priority 1 (promoted to top)
 *   - Untried/other locators → keep relative order, shifted down
 *   - Failed locators        → pushed to the end
 *
 * SKIPS writing entirely when winner=loc1 AND no failures
 * (nothing changed, no point touching the file for that element).
 */
public class LocatorPriorityUpdater {

    public static void updateExcel(String filePath) {

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook   = new XSSFWorkbook(fis)) {

            Map<String, Integer> successMap = LocatorUsageTracker.getSuccessMap();
            Map<String, Long>    failureMap = LocatorUsageTracker.getFailureMap();

            boolean anyChange = false;

            for (Map.Entry<String, Integer> successEntry : successMap.entrySet()) {

                String key       = successEntry.getKey();
                int    usedIndex = successEntry.getValue(); // 1-based

                String[] parts   = key.split("\\|");
                String sheetName = parts[0];
                String sno       = parts[1];
                String eleName   = parts[2];
                String eleType   = parts[3];

                long failureBits = failureMap.getOrDefault(key, 0L);

                // ── Nothing to do: loc1 worked and nothing failed ──────────────
                if (usedIndex == 1 && failureBits == 0L) {
                    System.out.printf(
                        "[PriorityUpdater] Skipped  : %s / %s [%s] → loc1 succeeded, no failures%n",
                        sheetName, eleName, eleType);
                    continue;
                }

                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) continue;

                // ── Collect all rows for this element group ────────────────────
                List<Row> groupRows    = new ArrayList<>();
                String currentSno      = "";
                String currentEleName  = "";
                String currentEleType  = "";
                boolean insideGroup    = false;

                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) continue;

                    String snoCellValue   = readSno(row.getCell(0));
                    String eleNameCellVal = cellToString(row.getCell(1));
                    String eleTypeCellVal = cellToString(row.getCell(2));

                    if (!snoCellValue.isEmpty())   currentSno     = snoCellValue;
                    if (!eleNameCellVal.isEmpty())  currentEleName = eleNameCellVal;
                    if (!eleTypeCellVal.isEmpty())  currentEleType = eleTypeCellVal;

                    boolean matches = currentSno.equalsIgnoreCase(sno)
                            && currentEleName.equalsIgnoreCase(eleName)
                            && currentEleType.equalsIgnoreCase(eleType);

                    if (insideGroup && !matches) break; // past the group, stop early

                    if (matches) {
                        groupRows.add(row);
                        insideGroup = true;
                    }
                }

                if (groupRows.isEmpty() || usedIndex > groupRows.size()) continue;

                // ── Split into: winner | survivors | failures ──────────────────
                Row winner = groupRows.remove(usedIndex - 1);

                List<Row> survivors = new ArrayList<>();
                List<Row> failures  = new ArrayList<>();

                for (int ri = 0; ri < groupRows.size(); ri++) {
                    int originalOneBasedIdx = (ri < usedIndex - 1) ? (ri + 1) : (ri + 2);
                    boolean failed = ((failureBits >> (originalOneBasedIdx - 1)) & 1L) == 1L;
                    (failed ? failures : survivors).add(groupRows.get(ri));
                }

                // ── Rewrite Priority column: winner=1, survivors=2..n, failures=last ──
                List<Row> ordered = new ArrayList<>();
                ordered.add(winner);
                ordered.addAll(survivors);
                ordered.addAll(failures);

                for (int p = 0; p < ordered.size(); p++) {
                    Row  row          = ordered.get(p);
                    Cell priorityCell = row.getCell(5);
                    if (priorityCell == null) priorityCell = row.createCell(5);
                    priorityCell.setCellValue(p + 1);
                }

                System.out.printf(
                    "[PriorityUpdater] Updated  : %s / %s [%s] → winner=loc%d, failed=%d row(s)%n",
                    sheetName, eleName, eleType, usedIndex, failures.size());

                anyChange = true;
            }

            // ── Only write the file if at least one element needed updating ───
            if (anyChange) {
                try (FileOutputStream fos = new FileOutputStream(filePath)) {
                    workbook.write(fos);
                }
                System.out.println("[PriorityUpdater] Excel saved with updated priorities.");
            } else {
                System.out.println("[PriorityUpdater] No changes needed. Excel not modified.");
            }

            LocatorUsageTracker.clear();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String readSno(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.NUMERIC)
            return String.valueOf((int) cell.getNumericCellValue());
        return cell.toString().trim();
    }

    private static String cellToString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING)  return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC)
            return String.valueOf((int) cell.getNumericCellValue()).trim();
        return "";
    }
}