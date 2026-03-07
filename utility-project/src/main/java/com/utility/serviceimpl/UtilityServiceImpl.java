package com.utility.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.utility.service.UtilityService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class UtilityServiceImpl implements UtilityService {

    @Override
    public String handleFileUpload(MultipartFile file, String sheet) {
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Map<String, Object> result = new LinkedHashMap<>();
            
            boolean processAllSheets = "all".equalsIgnoreCase(sheet);
            Sheet scoreDetailsSheet = null;
            
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet currentSheet = workbook.getSheetAt(s);
                
                if ("Score Details".equalsIgnoreCase(currentSheet.getSheetName())) {
                    scoreDetailsSheet = currentSheet;
                } else if (processAllSheets) {
                    List<Map<String, String>> data = new ArrayList<>();
                    int headerRowCount = findHeaderRowCount(currentSheet);
                    List<String> headers = buildHeaders(currentSheet, headerRowCount);
                    
                    for (int i = headerRowCount; i <= currentSheet.getLastRowNum(); i++) {
                        Row row = currentSheet.getRow(i);
                        if (row != null && !isEmptyRow(row)) {
                            Map<String, String> rowData = new LinkedHashMap<>();
                            for (int j = 0; j < headers.size(); j++) {
                                Cell cell = row.getCell(j);
                                String value = getCellValue(cell);
                                rowData.put(headers.get(j), value);
                            }
                            data.add(rowData);
                        }
                    }
                    result.put(currentSheet.getSheetName(), data);
                }
            }
            
            if (scoreDetailsSheet != null) {
                List<Map<String, Object>> chartsList = transformScoreDetailsSheetByIds(scoreDetailsSheet);
                result.put("charts", chartsList);
            }
            
            result.put("status", "success");
            workbook.close();
            return new ObjectMapper().writeValueAsString(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process Excel file", e);
        }
    }

    private List<Map<String, Object>> transformScoreDetailsSheetByIds(Sheet sheet) {
        List<Map<String, Object>> chartsList = new ArrayList<>();
        Set<String> uniqueIds = new LinkedHashSet<>();
        
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null && !isEmptyRow(row)) {
                String id = getCellValue(row.getCell(0));
                if (!id.isEmpty() && !"--".equals(id)) {
                    uniqueIds.add(id.contains(".") ? id.substring(0, id.indexOf(".")) : id);
                }
            }
        }
        
        for (String chartId : uniqueIds) {
            Map<String, Object> chartData = new LinkedHashMap<>();
            chartData.put("chart_id", chartId);
            chartData.putAll(transformScoreDetailsSheetForId(sheet, chartId));
            chartsList.add(chartData);
        }
        
        return chartsList;
    }
    
    private Map<String, Object> transformScoreDetailsSheetForId(Sheet sheet, String targetId) {
        Map<String, Object> result = new LinkedHashMap<>();
        
        String[] scoreVersions = {"score_v24", "score_v28", "CY2024"};
        
        for (String version : scoreVersions) {
            Map<String, Object> versionData = new LinkedHashMap<>();
            Map<String, Object> demographic = new LinkedHashMap<>();
            Map<String, Object> diagnosis = new LinkedHashMap<>();
            Map<String, Object> diseaseInteraction = new LinkedHashMap<>();
            Map<String, Object> total = new LinkedHashMap<>();
            
            versionData.put("Demographic", demographic);
            versionData.put("Diagnosis", diagnosis);
            versionData.put("Disease Interaction", diseaseInteraction);
            versionData.put("Total", total);
            
            result.put(version, versionData);
        }
        
        for (int i = 2; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isEmptyRow(row)) continue;
            
            String id = getCellValue(row.getCell(0));
            String normalizedId = id.contains(".") ? id.substring(0, id.indexOf(".")) : id;
            if (!targetId.equals(normalizedId)) continue;
            
            String category = getCellValue(row.getCell(1));
            String icd10 = getCellValue(row.getCell(2));
            
            if ("Demo".equalsIgnoreCase(category)) {
                processDemo(row, result, icd10);
            } else if ("Diagnosis".equalsIgnoreCase(category)) {
                processDiagnosis(row, result, icd10);
            } else if ("Interactions".equalsIgnoreCase(category)) {
                processInteractions(row, result, icd10);
            }
        }
        
        return result;
    }
    
    private void processDemo(Row row, Map<String, Object> result, String name) {
        Map<String, Object> v24Data = (Map<String, Object>) result.get("score_v24");
        Map<String, Object> v28Data = (Map<String, Object>) result.get("score_v28");
        Map<String, Object> cy2024Data = (Map<String, Object>) result.get("CY2024");
        
        Map<String, Object> v24Demo = (Map<String, Object>) v24Data.get("Demographic");
        Map<String, Object> v28Demo = (Map<String, Object>) v28Data.get("Demographic");
        Map<String, Object> cy2024Demo = (Map<String, Object>) cy2024Data.get("Demographic");
        
        Map<String, Object> ageGenderV24 = new LinkedHashMap<>();
        ageGenderV24.put("Current_Year", createPaymentScore(row, 4, 5));
        ageGenderV24.put("All", createPaymentScore(row, 6, 7));
        v24Demo.put(name, ageGenderV24);
        
        Map<String, Object> ageGenderV28 = new LinkedHashMap<>();
        ageGenderV28.put("Current_Year", createPaymentScore(row, 9, 10));
        ageGenderV28.put("All", createPaymentScore(row, 11, 12));
        v28Demo.put(name, ageGenderV28);
        
        Map<String, Object> ageGenderCY = new LinkedHashMap<>();
        ageGenderCY.put("Current_Year", createPaymentScore(row, 13, 14));
        ageGenderCY.put("All", createPaymentScore(row, 15, 16));
        cy2024Demo.put(name, ageGenderCY);
    }
    
    private void processDiagnosis(Row row, Map<String, Object> result, String icd10) {
        Map<String, Object> v24Data = (Map<String, Object>) result.get("score_v24");
        Map<String, Object> v28Data = (Map<String, Object>) result.get("score_v28");
        Map<String, Object> cy2024Data = (Map<String, Object>) result.get("CY2024");
        
        Map<String, Object> v24Diag = (Map<String, Object>) v24Data.get("Diagnosis");
        Map<String, Object> v28Diag = (Map<String, Object>) v28Data.get("Diagnosis");
        Map<String, Object> cy2024Diag = (Map<String, Object>) cy2024Data.get("Diagnosis");
        
        String hccV24 = getCellValue(row.getCell(3));
        String hccV28 = getCellValue(row.getCell(8));
        
        Map<String, Object> diagV24 = new LinkedHashMap<>();
        diagV24.put("Current_Year", createPaymentScore(row, 4, 5));
        diagV24.put("All", createPaymentScore(row, 6, 7));
        if (!hccV24.isEmpty() && !"--".equals(hccV24)) {
            diagV24.put("hcc", "HCC " + hccV24);
            diagV24.put("icd10", icd10);
        }
        v24Diag.put("HCC Count".equals(icd10) ? icd10 : ("HCC " + hccV24), diagV24);
        
        Map<String, Object> diagV28 = new LinkedHashMap<>();
        diagV28.put("Current_Year", createPaymentScore(row, 9, 10));
        diagV28.put("All", createPaymentScore(row, 11, 12));
        if (!hccV28.isEmpty() && !"--".equals(hccV28)) {
            diagV28.put("hcc", "HCC " + hccV28);
            diagV28.put("icd10", icd10);
        }
        v28Diag.put("HCC Count".equals(icd10) ? icd10 : ("HCC " + hccV28), diagV28);
        
        Map<String, Object> diagCY = new LinkedHashMap<>();
        diagCY.put("Current_Year", createPaymentScore(row, 13, 14));
        diagCY.put("All", createPaymentScore(row, 15, 16));
        if ("HCC Count".equals(icd10)) {
            cy2024Diag.put(icd10, diagCY);
        } else {
            diagCY.put("hcc_24", hccV24.isEmpty() || "--".equals(hccV24) ? "" : "HCC " + hccV24);
            diagCY.put("hcc_28", hccV28.isEmpty() || "--".equals(hccV28) ? "" : "HCC " + hccV28);
            cy2024Diag.put(icd10, diagCY);
        }
    }
    
    private void processInteractions(Row row, Map<String, Object> result, String interactionName) {
        Map<String, Object> v24Data = (Map<String, Object>) result.get("score_v24");
        Map<String, Object> v28Data = (Map<String, Object>) result.get("score_v28");
        Map<String, Object> cy2024Data = (Map<String, Object>) result.get("CY2024");
        
        Map<String, Object> v24Inter = (Map<String, Object>) v24Data.get("Disease Interaction");
        Map<String, Object> v28Inter = (Map<String, Object>) v28Data.get("Disease Interaction");
        Map<String, Object> cy2024Inter = (Map<String, Object>) cy2024Data.get("Disease Interaction");
        
        Map<String, Object> interV24 = new LinkedHashMap<>();
        interV24.put("Current_Year", createPaymentScore(row, 4, 5));
        interV24.put("All", createPaymentScore(row, 6, 7));
        v24Inter.put(interactionName, interV24);
        
        Map<String, Object> interV28 = new LinkedHashMap<>();
        interV28.put("Current_Year", createPaymentScore(row, 9, 10));
        interV28.put("All", createPaymentScore(row, 11, 12));
        v28Inter.put(interactionName, interV28);
        
        Map<String, Object> interCY = new LinkedHashMap<>();
        interCY.put("Current_Year", createPaymentScore(row, 13, 14));
        interCY.put("All", createPaymentScore(row, 15, 16));
        cy2024Inter.put(interactionName, interCY);
    }
    
    private Map<String, Object> createPaymentScore(Row row, int scoreCol, int paymentCol) {
        Map<String, Object> result = new LinkedHashMap<>();
        String score = getCellValue(row.getCell(scoreCol));
        String payment = getCellValue(row.getCell(paymentCol));
        result.put("RAF_Score", score.isEmpty() ? null : score);
        result.put("MA_Payment", payment.isEmpty() ? null : payment);
        return result;
    }

    private int findHeaderRowCount(Sheet sheet) {
        for (int i = 0; i <= Math.min(10, sheet.getLastRowNum()); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell firstCell = row.getCell(0);
                if (firstCell != null && firstCell.getCellType() == CellType.NUMERIC) {
                    return i;
                }
            }
        }
        return 3;
    }

    private List<String> buildHeaders(Sheet sheet, int headerRowCount) {
        List<String> headers = new ArrayList<>();
        Map<Integer, CellRangeAddress> mergedRegions = getMergedRegions(sheet);
        
        int maxCols = 0;
        for (int i = 0; i < headerRowCount; i++) {
            Row row = sheet.getRow(i);
            if (row != null && row.getLastCellNum() > maxCols) {
                maxCols = row.getLastCellNum();
            }
        }
        
        for (int col = 0; col < maxCols; col++) {
            StringBuilder header = new StringBuilder();
            for (int row = 0; row < headerRowCount; row++) {
                String cellValue = getMergedCellValue(sheet, row, col, mergedRegions);
                if (!cellValue.isEmpty()) {
                    if (header.length() > 0) header.append("_");
                    header.append(cellValue.trim());
                }
            }
            headers.add(header.toString());
        }
        return headers;
    }

    private Map<Integer, CellRangeAddress> getMergedRegions(Sheet sheet) {
        Map<Integer, CellRangeAddress> mergedRegions = new HashMap<>();
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress region = sheet.getMergedRegion(i);
            for (int row = region.getFirstRow(); row <= region.getLastRow(); row++) {
                for (int col = region.getFirstColumn(); col <= region.getLastColumn(); col++) {
                    mergedRegions.put(row * 10000 + col, region);
                }
            }
        }
        return mergedRegions;
    }

    private String getMergedCellValue(Sheet sheet, int rowIdx, int colIdx, Map<Integer, CellRangeAddress> mergedRegions) {
        int key = rowIdx * 10000 + colIdx;
        if (mergedRegions.containsKey(key)) {
            CellRangeAddress region = mergedRegions.get(key);
            Row row = sheet.getRow(region.getFirstRow());
            if (row != null) {
                Cell cell = row.getCell(region.getFirstColumn());
                return getCellValue(cell);
            }
        } else {
            Row row = sheet.getRow(rowIdx);
            if (row != null) {
                Cell cell = row.getCell(colIdx);
                return getCellValue(cell);
            }
        }
        return "";
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    private boolean isEmptyRow(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValue(cell).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String handleSendMail(MultipartFile file1, MultipartFile file2, String mailSubject, String mailBody) {
        return "Mail sent with subject: " + mailSubject + ", attachments: " + 
               file1.getOriginalFilename() + ", " + file2.getOriginalFilename();
    }
}
