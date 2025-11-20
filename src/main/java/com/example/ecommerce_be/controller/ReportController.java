package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.DailyRevenueDTO;
import com.example.ecommerce_be.model.MonthlyRevenueDTO;
import com.example.ecommerce_be.model.ProductReportDTO;
import com.example.ecommerce_be.service.SalesReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private SalesReportService reportService;

    @GetMapping("/product-sales")
    public ResponseEntity<List<ProductReportDTO>> getProductSalesReport() {
        return ResponseEntity.ok(reportService.getProductSalesReport());
    }
    @GetMapping("/product-sales/monthly")
    public ResponseEntity<List<ProductReportDTO>> getMonthlyReport(
            @RequestParam int year,
            @RequestParam int month) {
        List<ProductReportDTO> report = reportService.getMonthlySalesReport(year, month);
        return ResponseEntity.ok(report);
    }

    @GetMapping("/product-sales/excel")
    public void downloadExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=product_sales_report.xlsx");

        List<ProductReportDTO> report = reportService.getProductSalesReport();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sales Report");


        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Product ID");
        header.createCell(1).setCellValue("Product Name");
        header.createCell(2).setCellValue("Have Sold");
        header.createCell(3).setCellValue("Total Revenue");


        int rowIdx = 1;
        for (ProductReportDTO dto : report) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(dto.getProductId());
            row.createCell(1).setCellValue(dto.getProductName());
            row.createCell(2).setCellValue(dto.getHaveSold());
            row.createCell(3).setCellValue(dto.getTotalRevenue());
        }

        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @GetMapping("/revenue/monthly")
    public ResponseEntity<List<MonthlyRevenueDTO>> getMonthlyRevenue(@RequestParam int year) {
        List<MonthlyRevenueDTO> data = reportService.getMonthlyRevenueByYear(year);
        return ResponseEntity.ok(data);
    }
    @GetMapping("/revenue/daily")
    public ResponseEntity<List<DailyRevenueDTO>> getDailyRevenue(
            @RequestParam int year,
            @RequestParam int month) {
        List<DailyRevenueDTO> data = reportService.getDailyRevenue(year, month);
        return ResponseEntity.ok(data);
    }
    @GetMapping("/payment-stats")
    public ResponseEntity<Map<String, Object>> getPaymentRevenueStats() {
        return ResponseEntity.ok(reportService.getRevenueStats());
    }
}
