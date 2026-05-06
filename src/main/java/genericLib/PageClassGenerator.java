package genericLib;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.*;

/**
 * Reads a WebPages.xlsx file and generates Java Page class files
 * under repo/Pages/ for each sheet.
 *
 * Dependencies (add to pom.xml or classpath):
 *   - org.apache.poi:poi:5.2.3
 *   - org.apache.poi:poi-ooxml:5.2.3
 */
public class PageClassGenerator {

    // ---------------------------------------------------------------
    // Configuration — update these paths as needed
    // ---------------------------------------------------------------
    private static final String EXCEL_FILE_PATH = "./src/main/resources/WebPages.xlsx";
    private static final String OUTPUT_DIR       = "./src/main/java/repo/Pages";
    // ---------------------------------------------------------------

    public static void main(String[] args) throws Exception {

        String excelPath = (args.length > 0) ? args[0] : EXCEL_FILE_PATH;
        String outputDir = (args.length > 1) ? args[1] : OUTPUT_DIR;

        File outFolder = new File(outputDir);
        if (!outFolder.exists()) outFolder.mkdirs();

        try (FileInputStream fis = new FileInputStream(excelPath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            int sheetCount = workbook.getNumberOfSheets();
            System.out.println("Found " + sheetCount + " sheet(s) in " + excelPath);

            for (int i = 0; i < sheetCount; i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName().trim();

                List<ElementInfo> elements = parseSheet(sheet);
                if (elements.isEmpty()) {
                    System.out.println("  [SKIP] " + sheetName + " — no elements found.");
                    continue;
                }

                String javaCode = generateJavaClass(sheetName, elements);
                File outFile = new File(outFolder, sheetName + ".java");
                try (PrintWriter pw = new PrintWriter(new FileWriter(outFile))) {
                    pw.print(javaCode);
                }
                System.out.println("  [OK]   Generated: " + outFile.getPath()
                        + "  (" + elements.size() + " method(s))");
            }
        }

        System.out.println("Done.");
    }

    // ------------------------------------------------------------------
    // Parse one sheet → list of unique elements (rows where Sno != null)
    // ------------------------------------------------------------------
    private static List<ElementInfo> parseSheet(Sheet sheet) {

        List<ElementInfo> result = new ArrayList<>();

        // Identify header row and column indices
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) return result;

        Map<String, Integer> colIndex = new HashMap<>();
        for (Cell cell : headerRow) {
            String header = getCellString(cell).trim().toLowerCase();
            colIndex.put(header, cell.getColumnIndex());
        }

        Integer snoCol     = colIndex.get("sno");
        Integer nameCol    = colIndex.get("elename");
        Integer typeCol    = colIndex.get("eletype");

        if (snoCol == null || nameCol == null || typeCol == null) {
            System.err.println("    WARNING: Required columns (Sno/EleName/EleType) not found.");
            return result;
        }

        for (int r = 1; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;

            Cell snoCell = row.getCell(snoCol);
            if (snoCell == null) continue;

            // Only process rows that have a Sno value (i.e., new element group)
            String snoValue = getCellString(snoCell).trim();
            if (snoValue.isEmpty()) continue;

            String eleName = getCellString(row.getCell(nameCol)).trim();
            String eleType = getCellString(row.getCell(typeCol)).trim();

            if (!eleName.isEmpty() && !eleType.isEmpty()) {
                result.add(new ElementInfo(eleName, eleType));
            }
        }

        return result;
    }

    // ------------------------------------------------------------------
    // Generate the full Java class source for one page
    // ------------------------------------------------------------------
    private static String generateJavaClass(String sheetName, List<ElementInfo> elements) {

        StringBuilder sb = new StringBuilder();

        sb.append("package repo.Pages;\n\n");
        sb.append("import java.util.Map;\n\n");
        sb.append("import genericLib.ConstantData;\n");
        sb.append("import genericLib.LocatorUtilities;\n\n");
        sb.append("public class ").append(sheetName).append(" {\n\n");
        sb.append("\tstatic String xlFilePath = ConstantData.webElementExcelPath;\n");
        sb.append("\tstatic String sheetName  = \"").append(sheetName).append("\";\n");

        for (ElementInfo el : elements) {
            String methodName = toMethodName(el.eleName, el.eleType);
            sb.append("\n");
            sb.append("\tpublic static Map<String, Object> ").append(methodName).append("()\n");
            sb.append("\t{\n");
            sb.append("\t\treturn LocatorUtilities.getElementLocators(xlFilePath, sheetName, \"")
              .append(el.eleName).append("\", \"").append(el.eleType).append("\");\n");
            sb.append("\t}\n");
        }

        sb.append("}\n");
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Converts "Search Products..." + "TextBox" → searchProductsTextBox */
    private static String toMethodName(String eleName, String eleType) {
        // Strip non-alphanumeric characters (keep spaces for word splitting)
        String cleanName = eleName.replaceAll("[^a-zA-Z0-9 ]", "").trim();
        String cleanType = eleType.replaceAll("[^a-zA-Z0-9 ]", "").trim();

        String[] nameWords = cleanName.split("\\s+");
        String[] typeWords = cleanType.split("\\s+");

        StringBuilder sb = new StringBuilder();

        // First word of name → lowerCamel
        if (nameWords.length > 0 && !nameWords[0].isEmpty()) {
            sb.append(Character.toLowerCase(nameWords[0].charAt(0)))
              .append(nameWords[0].substring(1));
        }
        // Remaining name words → UpperCamel
        for (int i = 1; i < nameWords.length; i++) {
            if (!nameWords[i].isEmpty())
                sb.append(Character.toUpperCase(nameWords[i].charAt(0)))
                  .append(nameWords[i].substring(1));
        }
        // All type words → UpperCamel (appended)
        for (String word : typeWords) {
            if (!word.isEmpty())
                sb.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1));
        }

        return sb.toString();
    }

    private static String getCellString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default:      return "";
        }
    }

    // ------------------------------------------------------------------
    // Data holder
    // ------------------------------------------------------------------
    private static class ElementInfo {
        final String eleName;
        final String eleType;

        ElementInfo(String eleName, String eleType) {
            this.eleName = eleName;
            this.eleType = eleType;
        }
    }
}