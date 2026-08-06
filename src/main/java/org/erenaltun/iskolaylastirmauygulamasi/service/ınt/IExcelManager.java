package org.erenaltun.iskolaylastirmauygulamasi.service.ınt;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.web.multipart.MultipartFile;

public interface IExcelManager {
    void importExcel(MultipartFile file) throws Exception;
    void importPersoneller(Sheet sheet);
    void importCihazlarVeGsmHatlari(Sheet sheet);
    void importSistemOdasi(Sheet sheet);
    byte[] exportInventoryToExcel() throws Exception;
    void exportCihazlarSheet(Workbook wb, CellStyle headerStyle, CellStyle titleStyle, CellStyle borderStyle);
    void exportPersonelSheet(Workbook wb, CellStyle headerStyle, CellStyle borderStyle);
    void exportSistemOdasiSheet(Workbook wb, CellStyle headerStyle, CellStyle titleStyle, CellStyle borderStyle);
    void writeHeaderRow(Sheet sheet, CellStyle style, String[] headers, int rowIndex);
    String extractBarkod(String destekField);
    CellStyle buildHeaderStyle(Workbook wb);
    CellStyle buildTitleStyle(Workbook wb);
    String str(Row row, int col);
    String nullSafe(String s);


}
