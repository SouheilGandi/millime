package com.proxy.pay.helpers;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import com.proxy.pay.entities.BlackListEntity;
import com.proxy.pay.models.BlackListModel;

public class ExcelHelper {
    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String[] HEADERs = { "Id", "Title", "Description", "Published" };
    static String SHEET = "Feuil1";

    public static boolean hasExcelFormat(MultipartFile file) {

        if (!TYPE.equals(file.getContentType())) {
            return false;
        }

        return true;
    }

    public static InputStream loadFileFromPath(String path) {
        try {
            InputStream excelFileToRead = new FileInputStream(path);

            return excelFileToRead;
        } catch (Exception e) {
            return null;
        }
    }
    public static List<BlackListEntity> loadBlackListFromPath(String path){

        InputStream inputStream =loadFileFromPath( path);
        List<BlackListEntity>list=null;
        if (inputStream != null)
                list= excelToBlackListModels(inputStream);


        return list;
    }



    public static ByteArrayInputStream blackListModelsToExcel(List<BlackListModel> blackListModels) {

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream();) {
            Sheet sheet = workbook.createSheet(SHEET);

            // Header
            Row headerRow = sheet.createRow(0);

            for (int col = 0; col < HEADERs.length; col++) {
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(HEADERs[col]);
            }

            int rowIdx = 1;
            for (BlackListModel blackListModel : blackListModels) {
                Row row = sheet.createRow(rowIdx++);

                // row.createCell(0).setCellValue(blackListModel.getId());
                // row.createCell(1).setCellValue(blackListModel.getTitle());
                // row.createCell(2).setCellValue(blackListModel.getDescription());
                // row.createCell(3).setCellValue(blackListModel.isPublished());
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException("fail to import data to Excel file: " + e.getMessage());
        }
    }

    public static List<BlackListEntity> excelToBlackListModels(InputStream is) {
        try {
            Workbook workbook = new XSSFWorkbook(is);

            Sheet sheet = workbook.getSheet(SHEET);
            Iterator<Row> rows = sheet.iterator();

            List<BlackListEntity> blackListModels = new ArrayList<BlackListEntity>();

            int rowNumber = 0;
            while (rows.hasNext()) {
                Row currentRow = rows.next();

                // skip header
                if (rowNumber == 0 || rowNumber == 1)  {
                    rowNumber++;
                    continue;
                }

                Iterator<Cell> cellsInRow = currentRow.iterator();

                BlackListEntity blackListEntity = new BlackListEntity();

                int cellIdx = 0;
                while (cellsInRow.hasNext()) {
                    Cell currentCell = cellsInRow.next();

                    switch (cellIdx) {
                        case 0:
                            // blackListModel.setId((long) currentCell.getNumericCellValue());
                            break;

                        case 1:
                        blackListEntity.setBlackListPrenom(currentCell.getStringCellValue());
                            break;

                        case 2:
                        blackListEntity.setBlackListNom(currentCell.getStringCellValue());
                        break;

                        case 11:
                        blackListEntity.setBlackListPieceIdentiteNo(currentCell.getStringCellValue());
                        break;

                        default:
                            break;
                    }

                    cellIdx++;
                }

                blackListModels.add(blackListEntity);
            }

            workbook.close();

            return blackListModels;
        } catch (IOException e) {
            throw new RuntimeException("fail to parse Excel file: " + e.getMessage());
        }
    }
}
