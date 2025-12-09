package com.milinium.bodega.modules.reporte.services;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.milinium.bodega.models.Venta;
import com.milinium.bodega.modules.reporte.dto.SalesDataResponse;
import com.milinium.bodega.modules.reporte.dto.TopProductResponse;
import com.milinium.bodega.repository.DetalleVentaRepository;
import com.milinium.bodega.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;

    public List<SalesDataResponse> getSalesData(LocalDate startDate, LocalDate endDate) {
        LocalDateTime inicio = startDate.atStartOfDay();
        LocalDateTime fin = endDate.atTime(LocalTime.MAX);

        List<Venta> ventas = ventaRepository.findByDateRange(inicio, fin);

        Map<String, SalesDataAccumulator> salesByDate = new HashMap<>();

        for (Venta venta : ventas) {
            if ("Completada".equals(venta.getEstado())) {
                String dateKey = venta.getFechaHora().toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
                salesByDate.computeIfAbsent(dateKey, k -> new SalesDataAccumulator())
                        .add(venta.getTotal());
            }
        }

        List<SalesDataResponse> result = new ArrayList<>();
        LocalDate current = startDate;

        while (!current.isAfter(endDate)) {
            String dateKey = current.format(DateTimeFormatter.ISO_LOCAL_DATE);
            SalesDataAccumulator accumulator = salesByDate.getOrDefault(dateKey, new SalesDataAccumulator());

            result.add(SalesDataResponse.builder()
                    .date(dateKey)
                    .total(accumulator.total)
                    .cantidad(accumulator.count)
                    .build());

            current = current.plusDays(1);
        }

        return result;
    }

    public List<TopProductResponse> getTopProducts(LocalDate startDate, LocalDate endDate) {
        LocalDateTime inicio = startDate.atStartOfDay();
        LocalDateTime fin = endDate.atTime(LocalTime.MAX);

        List<Object[]> results = detalleVentaRepository.findTopProductsByDateRange(inicio, fin);

        return results.stream()
                .limit(10)
                .map(row -> TopProductResponse.builder()
                        .producto((String) row[0])
                        .cantidad(((Number) row[1]).intValue())
                        .total((BigDecimal) row[2])
                        .build())
                .toList();
    }

    public byte[] exportSalesToExcel(LocalDate startDate, LocalDate endDate) throws IOException {
        List<SalesDataResponse> salesData = getSalesData(startDate, endDate);
        List<TopProductResponse> topProducts = getTopProducts(startDate, endDate);

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // Estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            // Estilo para celdas
            CellStyle cellStyle = workbook.createCellStyle();
            cellStyle.setBorderBottom(BorderStyle.THIN);
            cellStyle.setBorderTop(BorderStyle.THIN);
            cellStyle.setBorderLeft(BorderStyle.THIN);
            cellStyle.setBorderRight(BorderStyle.THIN);

            // Estilo para moneda
            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.cloneStyleFrom(cellStyle);
            DataFormat format = workbook.createDataFormat();
            currencyStyle.setDataFormat(format.getFormat("S/ #,##0.00"));

            // Hoja 1: Ventas por día
            Sheet salesSheet = workbook.createSheet("Ventas por Día");
            org.apache.poi.ss.usermodel.Row headerRow = salesSheet.createRow(0);
            
            String[] salesHeaders = {"Fecha", "Cantidad de Ventas", "Total (S/)"};
            for (int i = 0; i < salesHeaders.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                cell.setCellValue(salesHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            BigDecimal grandTotal = BigDecimal.ZERO;
            int totalSales = 0;
            
            for (SalesDataResponse data : salesData) {
                org.apache.poi.ss.usermodel.Row row = salesSheet.createRow(rowNum++);
                
                org.apache.poi.ss.usermodel.Cell dateCell = row.createCell(0);
                dateCell.setCellValue(data.getDate());
                dateCell.setCellStyle(cellStyle);
                
                org.apache.poi.ss.usermodel.Cell cantidadCell = row.createCell(1);
                cantidadCell.setCellValue(data.getCantidad());
                cantidadCell.setCellStyle(cellStyle);
                
                org.apache.poi.ss.usermodel.Cell totalCell = row.createCell(2);
                totalCell.setCellValue(data.getTotal().doubleValue());
                totalCell.setCellStyle(currencyStyle);
                
                grandTotal = grandTotal.add(data.getTotal());
                totalSales += data.getCantidad();
            }

            // Fila de totales
            org.apache.poi.ss.usermodel.Row totalRow = salesSheet.createRow(rowNum);
            org.apache.poi.ss.usermodel.Cell totalLabel = totalRow.createCell(0);
            totalLabel.setCellValue("TOTAL");
            totalLabel.setCellStyle(headerStyle);
            
            org.apache.poi.ss.usermodel.Cell totalSalesCell = totalRow.createCell(1);
            totalSalesCell.setCellValue(totalSales);
            totalSalesCell.setCellStyle(headerStyle);
            
            org.apache.poi.ss.usermodel.Cell grandTotalCell = totalRow.createCell(2);
            grandTotalCell.setCellValue(grandTotal.doubleValue());
            grandTotalCell.setCellStyle(currencyStyle);

            for (int i = 0; i < salesHeaders.length; i++) {
                salesSheet.autoSizeColumn(i);
            }

            // Hoja 2: Top Productos
            Sheet productsSheet = workbook.createSheet("Top Productos");
            org.apache.poi.ss.usermodel.Row productHeaderRow = productsSheet.createRow(0);
            
            String[] productHeaders = {"Producto", "Cantidad Vendida", "Total (S/)"};
            for (int i = 0; i < productHeaders.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = productHeaderRow.createCell(i);
                cell.setCellValue(productHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            rowNum = 1;
            for (TopProductResponse product : topProducts) {
                org.apache.poi.ss.usermodel.Row row = productsSheet.createRow(rowNum++);
                
                org.apache.poi.ss.usermodel.Cell nombreCell = row.createCell(0);
                nombreCell.setCellValue(product.getProducto());
                nombreCell.setCellStyle(cellStyle);
                
                org.apache.poi.ss.usermodel.Cell cantidadCell = row.createCell(1);
                cantidadCell.setCellValue(product.getCantidad());
                cantidadCell.setCellStyle(cellStyle);
                
                org.apache.poi.ss.usermodel.Cell totalCell = row.createCell(2);
                totalCell.setCellValue(product.getTotal().doubleValue());
                totalCell.setCellStyle(currencyStyle);
            }

            for (int i = 0; i < productHeaders.length; i++) {
                productsSheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportSalesToPdf(LocalDate startDate, LocalDate endDate) throws DocumentException {
        List<SalesDataResponse> salesData = getSalesData(startDate, endDate);
        List<TopProductResponse> topProducts = getTopProducts(startDate, endDate);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        // Título
        com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
        Paragraph title = new Paragraph("Reporte de Ventas - Bodega Milenium", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Período
        com.lowagie.text.Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, Color.DARK_GRAY);
        Paragraph period = new Paragraph(
            "Período: " + startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + 
            " al " + endDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            subtitleFont
        );
        period.setAlignment(Element.ALIGN_CENTER);
        period.setSpacingAfter(20);
        document.add(period);

        // Tabla de Ventas por Día
        com.lowagie.text.Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
        Paragraph salesTitle = new Paragraph("Ventas por Día", sectionFont);
        salesTitle.setSpacingBefore(10);
        salesTitle.setSpacingAfter(10);
        document.add(salesTitle);

        PdfPTable salesTable = new PdfPTable(3);
        salesTable.setWidthPercentage(100);
        salesTable.setWidths(new float[]{2, 1.5f, 1.5f});

        // Headers
        com.lowagie.text.Font headerPdfFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Color headerBgColor = new Color(41, 128, 185);
        
        addTableHeader(salesTable, "Fecha", headerPdfFont, headerBgColor);
        addTableHeader(salesTable, "Cantidad", headerPdfFont, headerBgColor);
        addTableHeader(salesTable, "Total (S/)", headerPdfFont, headerBgColor);

        // Data
        com.lowagie.text.Font cellPdfFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        BigDecimal grandTotal = BigDecimal.ZERO;
        int totalSales = 0;

        for (SalesDataResponse data : salesData) {
            addTableCell(salesTable, data.getDate(), cellPdfFont);
            addTableCell(salesTable, String.valueOf(data.getCantidad()), cellPdfFont);
            addTableCell(salesTable, String.format("S/ %.2f", data.getTotal()), cellPdfFont);
            grandTotal = grandTotal.add(data.getTotal());
            totalSales += data.getCantidad();
        }

        // Total row
        com.lowagie.text.Font totalPdfFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
        addTableCell(salesTable, "TOTAL", totalPdfFont);
        addTableCell(salesTable, String.valueOf(totalSales), totalPdfFont);
        addTableCell(salesTable, String.format("S/ %.2f", grandTotal), totalPdfFont);

        document.add(salesTable);

        // Tabla de Top Productos
        Paragraph productsTitle = new Paragraph("Top 10 Productos Más Vendidos", sectionFont);
        productsTitle.setSpacingBefore(20);
        productsTitle.setSpacingAfter(10);
        document.add(productsTitle);

        PdfPTable productsTable = new PdfPTable(3);
        productsTable.setWidthPercentage(100);
        productsTable.setWidths(new float[]{3, 1, 1.5f});

        addTableHeader(productsTable, "Producto", headerPdfFont, headerBgColor);
        addTableHeader(productsTable, "Cantidad", headerPdfFont, headerBgColor);
        addTableHeader(productsTable, "Total (S/)", headerPdfFont, headerBgColor);

        for (TopProductResponse product : topProducts) {
            addTableCell(productsTable, product.getProducto(), cellPdfFont);
            addTableCell(productsTable, String.valueOf(product.getCantidad()), cellPdfFont);
            addTableCell(productsTable, String.format("S/ %.2f", product.getTotal()), cellPdfFont);
        }

        document.add(productsTable);

        // Footer
        Paragraph footer = new Paragraph(
            "Generado el: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
            FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY)
        );
        footer.setSpacingBefore(30);
        footer.setAlignment(Element.ALIGN_RIGHT);
        document.add(footer);

        document.close();
        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String text, com.lowagie.text.Font font, Color bgColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bgColor);
        cell.setPadding(8);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, com.lowagie.text.Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private static class SalesDataAccumulator {
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;

        void add(BigDecimal amount) {
            total = total.add(amount);
            count++;
        }
    }
}
