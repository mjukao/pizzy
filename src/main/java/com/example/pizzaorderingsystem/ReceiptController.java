package com.example.pizzaorderingsystem;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import com.example.model.Receipt;

public class ReceiptController {

    @FXML private TextArea txtReceipt;
    @FXML private Button btnClose;

    private Receipt receipt;

    public void setReceipt(Receipt receipt) {
        this.receipt = receipt;
        txtReceipt.setText(receipt.generateReceiptText());
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handlePrint() {
        // สำหรับการพิมพ์ (ยังไม่ implement)
        System.out.println("พิมพ์ใบเสร็จ:");
        System.out.println(receipt.generateReceiptText());
    }
}
