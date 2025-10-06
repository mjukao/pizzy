package com.example.pizzaorderingsystem;

import com.example.model.*;
import javafx.fxml.FXMLLoader;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


public class MainController implements Initializable {

    // ===== index ฝั่งซ้าย =====
    @FXML private Button btnCatPizza;
    @FXML private Button btnCatAppetizer;
    @FXML private Button btnCatBeverage;

    // ===== MENU =====
    @FXML private FlowPane flowProductMenu;
    @FXML private Label lblCurrentCategory;

    // ===== CART =====
    @FXML private TableView<CartItem> tblCart;
    @FXML private TableColumn<CartItem, String>  col_ProductName;
    @FXML private TableColumn<CartItem, Integer> col_Quantity;
    @FXML private TableColumn<CartItem, Double>  col_Price;

    // ===== MEMBER =====
    @FXML private TextField txtPhoneNumber;
    @FXML private Label lblMemberName;
    @FXML private Label lblMemberExpiry;

    // ===== OPTIONS =====
    @FXML private ToggleButton btnDineInToggle;

    // ===== TOTAL =====
    @FXML private Label lblSubtotal;
    @FXML private Label lblDiscount;          // ส่วนลดสมาชิกรวม (ตาม Order เดิม)
    @FXML private Label lblBirthdayDiscount;  // มีใน FXML หรือไม่ก็ได้
    @FXML private Label lblTotal;
    @FXML private Label lblPromotion;

    // ===== RIGHT: SHORTCUT BTNS =====
    @FXML private Button btnRemoveProduct;
    @FXML private Button btnCheckMember;
    @FXML private Button btnRegisterMember;
    @FXML private Button btnPayment;
    @FXML private Button btnClear;

    // ===== DATA =====
    private List<Product> productList;
    private List<Member> memberList;
    private Order currentOrder;
    private ObservableList<CartItem> cartItems;

    // ===== CONSTANTS =====
    private static final String TYPE_PIZZA      = "พิซซ่า";
    private static final String TYPE_APPETIZER  = "อาหารทานเล่น";
    private static final String TYPE_BEVERAGE   = "เครื่องดื่ม";

    // ตัวคูณราคาสำหรับขนาดพิซซ่า
    private static final double SIZE_M_PRICE_FACTOR = 1.00; // ถาดกลาง
    private static final double SIZE_L_PRICE_FACTOR = 1.25; // ถาดใหญ่ (ตัวอย่าง)

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Data
        initializeProducts();
        initializeMembers();
        currentOrder = new Order();

        // UI
        setupComponents();

        // default category
        loadProducts(TYPE_PIZZA);

        updateDisplay();
    }

    // ------------------------ Initial Data ------------------------

    private void initializeProducts() {
        productList = new ArrayList<>();

        // 🍕 พิซซ่า
        productList.add(new Product("พิซซ่าดับเบิลชีส", 299.0, TYPE_PIZZA));
        productList.add(new Product("พิซซ่าแฮมปูอัด", 279.0, TYPE_PIZZA));
        productList.add(new Product("พิซซ่าซีฟู้ด", 349.0, TYPE_PIZZA));
        productList.add(new Product("พิซซ่าฮาวายเอี้ยน", 128.0, TYPE_PIZZA));

        // 🍟 อาหารทานเล่น
        productList.add(new Product("เฟรนช์ฟรายส์", 89.0, TYPE_APPETIZER));
        productList.add(new Product("ชีสสติ๊ก", 119.0, TYPE_APPETIZER));
        productList.add(new Product("ไก่ทอดเกาหลี (5 ชิ้น)", 159.0, TYPE_APPETIZER));
        productList.add(new Product("ซีซาร์สลัด", 99.0, TYPE_APPETIZER));

        // 🥤 เครื่องดื่ม
        productList.add(new Product("โค้ก 1.25 ลิตร", 45.0, TYPE_BEVERAGE));
        productList.add(new Product("โค้กไม่มีน้ำตาล", 45.0, TYPE_BEVERAGE));
        productList.add(new Product("สไปรท์", 45.0, TYPE_BEVERAGE));
    }

    private void initializeMembers() {
        memberList = new ArrayList<>();
        memberList.add(new Member("พัทธดนย์", "0638786997", LocalDate.of(1990, 5, 15)));
        memberList.add(new Member("กิตติกร", "0971109689", LocalDate.now())); // วันเกิดวันนี้

        Member oldMember = new Member("ลองดู", "1111111111", LocalDate.of(1995, 5, 20));
        oldMember.setExpiryDate(LocalDate.now().minusDays(10)); // หมดอายุแล้ว
        oldMember.setMembershipYear(3);
        memberList.add(oldMember);
    }

    // ------------------------ UI setup ------------------------

    private void setupComponents() {
        // cart table
        cartItems = FXCollections.observableArrayList();

        col_ProductName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getName()));
        col_Quantity.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getQuantity()).asObject());
        col_Price.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getTotalPrice()).asObject());

        col_Price.setCellFactory(col -> new TableCell<CartItem, Double>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? "" : formatBaht(v));
            }
        });

        tblCart.setItems(cartItems);

        // dine-in default
        if (btnDineInToggle != null) {
            btnDineInToggle.setSelected(true);
            btnDineInToggle.setText("ทานที่ร้าน");
            currentOrder.setDineIn(true);
        }

        lblMemberName.setText("ไม่ได้เป็นสมาชิก");
        lblMemberExpiry.setText("");
    }

    // ------------------------ Category click ------------------------

    @FXML
    private void handleCategoryChange(ActionEvent event) {
        Button src = (Button) event.getSource();
        String full = src.getText();
        int sp = full.indexOf(" ");
        String cat = (sp > 0) ? full.substring(sp + 1).trim() : full.trim();
        loadProducts(cat);
    }

    // ------------------------ Load menu ------------------------

    private void loadProducts(String type) {
        if (flowProductMenu == null) return;
        flowProductMenu.getChildren().clear();
        if (lblCurrentCategory != null) lblCurrentCategory.setText(type);

        List<Product> list = productList.stream()
                .filter(p -> Objects.equals(p.getType(), type))
                .collect(Collectors.toList());

        for (Product p : list) {
            flowProductMenu.getChildren().add(buildProductCard(p));
        }
    }

    /** การ์ดสินค้า (ภาพ/ชื่อ/ราคา/แบดจ์) — ใช้สไตล์จาก style.css */
    private Button buildProductCard(Product p) {
        Button card = new Button();
        card.getStyleClass().add("product-card");
        card.setMinSize(240, 210);
        card.setPrefSize(260, 220);
        card.setMaxSize(320, 240);
        card.setUserData(p);
        card.setFocusTraversable(false);

        // รูป
        StackPane thumb = new StackPane();
        thumb.getStyleClass().add("product-thumb");
        ImageView iv = tryLoadProductImage(p);
        if (iv != null) {
            iv.setFitHeight(110);
            iv.setPreserveRatio(true);
            thumb.getChildren().add(iv);
        } else {
            Label emoji = new Label(emojiByType(p.getType()));
            emoji.getStyleClass().add("product-emoji");
            thumb.getChildren().add(emoji);
        }

        // แบดจ์ (ตัวอย่างตามชื่อ)
        Label badge = null;
        String n = p.getName();
        if (n.contains("ชีส")) {
            badge = new Label("ฮิต");
        } else if (n.contains("ซีฟู้ด")) {
            badge = new Label("ใหม่");
        }
        if (badge != null) {
            badge.getStyleClass().add("product-badge");
            StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            StackPane.setMargin(badge, new Insets(8, 8, 0, 0));
            StackPane overlay = new StackPane(thumb, badge);
            thumb = overlay;
        }

        // ชื่อ + ราคา
        Label title = new Label(p.getName());
        title.getStyleClass().add("product-title");
        title.setWrapText(true);

        Label price = new Label(formatBaht(p.getPrice()));
        price.getStyleClass().add("product-price");

        VBox meta = new VBox(6, title, price);
        meta.setAlignment(Pos.TOP_CENTER);

        VBox box = new VBox(12, thumb, meta);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(12, 14, 14, 14));

        card.setGraphic(box);

        // คลิก = เพิ่มสินค้า (ถ้าเป็นพิซซ่าจะถามขนาดก่อน)
        card.setOnAction(e -> {
            if (TYPE_PIZZA.equals(p.getType())) {
                Product sized = askPizzaSizeThenClone(p);
                if (sized != null) addToCart(sized, 1);
            } else {
                addToCart(p, 1);
            }
        });

        return card;
    }

    private String emojiByType(String type) {
        if (type == null) return "🧾";
        if (type.contains(TYPE_PIZZA))     return "🍕";
        if (type.contains(TYPE_APPETIZER)) return "🍟";
        if (type.contains(TYPE_BEVERAGE))  return "🥤";
        return "🧾";
    }

    /** พยายามโหลดรูปจาก /com/example/pizzaorderingsystem/images/*.png */
    private ImageView tryLoadProductImage(Product p) {
        String guess = null;
        String t = p.getType() == null ? "" : p.getType();
        if (TYPE_PIZZA.equals(t))      guess = "pizza.png";
        else if (TYPE_APPETIZER.equals(t)) guess = "appetizer.png";
        else if (TYPE_BEVERAGE.equals(t))  guess = "drink.png";

        if (guess != null) {
            String path = "/com/example/pizzaorderingsystem/images/" + guess;
            try (InputStream in = getClass().getResourceAsStream(path)) {
                if (in != null) return new ImageView(new Image(in));
            } catch (Exception ignore) {}
        }
        return null;
    }

    // ------------------------ Add / Remove ------------------------

    private void addToCart(Product product, int qty) {
        // รวมในตาราง (UI)
        CartItem existing = null;
        for (CartItem ci : cartItems) {
            if (ci.getProduct().getName().equals(product.getName())) {
                existing = ci; break;
            }
        }
        if (existing != null) existing.addQuantity(qty);
        else cartItems.add(new CartItem(product, qty));

        // รวมใน Order (ลอจิก)
        currentOrder.addProduct(product, qty);

        tblCart.refresh();
        updateDisplay();
    }

    @FXML
    private void handleRemoveProduct() {
        CartItem selected = tblCart.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("กรุณาเลือกสินค้าที่ต้องการลบ"); return; }

        currentOrder.removeProduct(selected.getProduct());
        cartItems.remove(selected);

        tblCart.refresh();
        updateDisplay();
    }

    // ------------------------ Member ------------------------

    @FXML
    private void handleCheckMember() {
        String phone = txtPhoneNumber.getText().trim();
        if (phone.isEmpty()) { showAlert("กรุณากรอกเบอร์โทรศัพท์"); return; }

        Member found = null;
        for (Member m : memberList) {
            if (m.getPhoneNumber().equals(phone)) { found = m; break; }
        }

        if (found != null) {
            currentOrder.setMember(found);
            lblMemberName.setText("สมาชิก: " + found.getName() + (found.isBirthday() ? " (วันเกิด! 🎉)" : ""));
            lblMemberExpiry.setText("หมดอายุ: " + found.getFormattedExpiryDate());
        } else {
            showAlert("ไม่พบข้อมูลสมาชิก");
            currentOrder.setMember(null);
            lblMemberName.setText("ไม่ได้เป็นสมาชิก");
            lblMemberExpiry.setText("");
        }
        updateDisplay();
    }

    @FXML
    private void handleRegisterMember() {
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("สมัครสมาชิกใหม่");
        dialog.setHeaderText("กรอกข้อมูลสมาชิกใหม่");

        ButtonType okType = new ButtonType("สมัครสมาชิก", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();  nameField.setPromptText("ชื่อ-นามสกุล");
        TextField phoneField = new TextField(); phoneField.setPromptText("เบอร์โทรศัพท์ (เช่น 0812345678)");
        DatePicker birthPicker = new DatePicker(); birthPicker.setPromptText("วันเกิด");
        birthPicker.setValue(LocalDate.now().minusYears(20));

        grid.add(new Label("ชื่อ-นามสกุล:"), 0, 0); grid.add(nameField, 1, 0);
        grid.add(new Label("เบอร์โทรศัพท์:"), 0, 1); grid.add(phoneField, 1, 1);
        grid.add(new Label("วันเกิด:"), 0, 2); grid.add(birthPicker, 1, 2);

        Node okBtn = dialog.getDialogPane().lookupButton(okType);
        okBtn.setDisable(true);

        Runnable validate = () -> {
            boolean valid = !nameField.getText().trim().isEmpty()
                    && !phoneField.getText().trim().isEmpty()
                    && birthPicker.getValue() != null
                    && isValidPhoneNumber(phoneField.getText().trim());
            okBtn.setDisable(!valid);
        };
        nameField.textProperty().addListener((o,a,b)->validate.run());
        phoneField.textProperty().addListener((o,a,b)->validate.run());
        birthPicker.valueProperty().addListener((o,a,b)->validate.run());

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(nameField::requestFocus);

        dialog.setResultConverter(btn -> {
            if (btn == okType) {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                LocalDate birth = birthPicker.getValue();

                for (Member ex : memberList) {
                    if (ex.getPhoneNumber().equals(phone)) {
                        Platform.runLater(() -> showAlert("เบอร์โทรศัพท์นี้เป็นสมาชิกอยู่แล้ว"));
                        return null;
                    }
                }
                return new Member(name, phone, birth);
            }
            return null;
        });

        Optional<Member> res = dialog.showAndWait();
        res.ifPresent(m -> {
            memberList.add(m);
            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("สำเร็จ");
            ok.setHeaderText("สมัครสมาชิกสำเร็จ");
            ok.setContentText(
                    "ชื่อ: " + m.getName() + "\n" +
                            "เบอร์โทร: " + m.getPhoneNumber() + "\n" +
                            "วันเกิด: " + m.getBirthDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n" +
                            "หมดอายุ: " + m.getFormattedExpiryDate() + "\n" +
                            "ค่าสมัคร: " + m.getMembershipFee() + " บาท"
            );
            ok.showAndWait();

            txtPhoneNumber.setText(m.getPhoneNumber());
            handleCheckMember();
        });
    }

    private boolean isValidPhoneNumber(String phone) {
        return phone.matches("\\d{3}-\\d{3}-\\d{4}") ||
                phone.matches("\\d{10}") ||
                phone.matches("0\\d{2}-\\d{3}-\\d{4}");
    }

    @FXML
    private void handleContinueMember() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("ต่ออายุสมาชิก");
        dialog.setHeaderText("กรอกเบอร์โทรสมาชิก");

        ButtonType okType = new ButtonType("ต่ออายุ", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField phoneField = new TextField(); phoneField.setPromptText("เบอร์โทรศัพท์");
        grid.add(new Label("เบอร์โทรศัพท์:"), 0, 0); grid.add(phoneField, 1, 0);

        Node okBtn = dialog.getDialogPane().lookupButton(okType);
        okBtn.setDisable(true);
        phoneField.textProperty().addListener((obs, o, n) -> okBtn.setDisable(n.trim().isEmpty()));

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> btn == okType ? phoneField.getText().trim() : null);

        Optional<String> res = dialog.showAndWait();
        res.ifPresent(phone -> {
            Member found = null;
            for (Member m : memberList) {
                if (m.getPhoneNumber().equals(phone)) { found = m; break; }
            }
            if (found == null) { showAlert("ไม่พบสมาชิกเบอร์นี้"); return; }

            if (!found.isExpired()) {
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), found.getExpiryDate());
                showAlert("สมาชิกยังไม่หมดอายุ\nเหลืออีก " + daysLeft + " วัน\nหมดอายุวันที่: " + found.getFormattedExpiryDate());
                return;
            }

            double fee = found.getMembershipFee();
            found.renewMembership();
            showAlert(
                    "ต่ออายุสมาชิกสำเร็จ!\n\n" +
                            "ชื่อ: " + found.getName() + "\n" +
                            "เบอร์โทร: " + found.getPhoneNumber() + "\n" +
                            "ปีสมาชิก: " + found.getMembershipYear() + "\n" +
                            "หมดอายุใหม่: " + found.getFormattedExpiryDate() + "\n" +
                            "ค่าสมัคร: " + fee + " บาท"
            );
        });
    }

    // ------------------------ Payment / Clear ------------------------

    @FXML
    private void handlePayment() {
        if (cartItems.isEmpty()) { showAlert("กรุณาเลือกสินค้าก่อนชำระเงิน"); return; }
        try {
            Receipt receipt = new Receipt(currentOrder);

            // โหลดหน้าใบเสร็จตามของเดิม
            FXMLLoader loader = new FXMLLoader(getClass().getResource("receipt.fxml"));
            Parent root = loader.load();
            ReceiptController rc = loader.getController();
            rc.setReceipt(receipt);

            Stage stage = new Stage();
            stage.setTitle("ใบเสร็จ");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            handleClear();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("เกิดข้อผิดพลาดในการแสดงใบเสร็จ");
        }
    }

    @FXML
    private void handleClear() {
        currentOrder.clear();
        cartItems.clear();
        txtPhoneNumber.clear();
        lblMemberName.setText("ไม่ได้เป็นสมาชิก");
        lblMemberExpiry.setText("");

        if (btnDineInToggle != null) {
            btnDineInToggle.setSelected(true);
            btnDineInToggle.setText("ทานที่ร้าน");
            currentOrder.setDineIn(true);
        }
        updateDisplay();
        tblCart.refresh();
    }

    // ------------------------ Toggle dine-in ------------------------

    @FXML
    private void handleDineInChanged() {
        boolean dineIn = btnDineInToggle.isSelected();
        currentOrder.setDineIn(dineIn);
        btnDineInToggle.setText(dineIn ? "ทานที่ร้าน" : "ซื้อกลับบ้าน");
        updateDisplay();
    }

    // ------------------------ Display sync ------------------------

    private void updateDisplay() {
        if (lblSubtotal != null) lblSubtotal.setText(formatBaht(currentOrder.getSubtotal()));
        if (lblDiscount != null) lblDiscount.setText(formatBaht(currentOrder.getMemberDiscount()));
        if (lblTotal != null) lblTotal.setText(formatBaht(currentOrder.getTotalPrice()));

        // ถ้า FXML มีแถว “ส่วนลดวันเกิด” ให้แสดง 0.00 โดยไม่ลบแถว (เพื่อ layout คงที่)
        if (lblBirthdayDiscount != null) {
            // Order เดิมรวมส่วนลดวันเกิดเข้ากับ memberDiscount แล้ว
            // จึงโชว์ 0.00 ไว้เป็นบรรทัดกำกับเฉย ๆ (ถ้าอัปเกรด Order ภายหลัง ค่อยเปลี่ยนมาโชว์จริง)
            lblBirthdayDiscount.setText(formatBaht(0.0));
            lblBirthdayDiscount.setVisible(true);
            lblBirthdayDiscount.setManaged(true);
        }

        if (lblPromotion != null) {
            if (currentOrder.hasWednesdayPromo()) {
                lblPromotion.setText("🎁 โปรวันพุธ! ได้พิซซ่าฟรี 1 ถาด เงื่อนไขเป็นไปตามที่ร้านกำหนด");
                lblPromotion.setVisible(true);
            } else {
                lblPromotion.setVisible(false);
            }
        }
    }

    // ------------------------ Utils ------------------------

    private String formatBaht(double v) {
        return String.format("%.2f บาท", v);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("แจ้งเตือน");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /** ถ้าเป็นพิซซ่า: ถามขนาด แล้วคืน Product ใหม่ (เปลี่ยนชื่อ/ราคา) โดยไม่แตะ Order logic */
    private Product askPizzaSizeThenClone(Product basePizza) {
        Dialog<String> dlg = new Dialog<>();
        dlg.setTitle("เลือกขนาดพิซซ่า");
        dlg.setHeaderText("กรุณาเลือกขนาดของ \"" + basePizza.getName() + "\"");

        ButtonType okType = new ButtonType("เพิ่มลงตะกร้า", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(okType, ButtonType.CANCEL);

        ToggleGroup tg = new ToggleGroup();
        RadioButton rbM = new RadioButton("ถาดกลาง");
        RadioButton rbL = new RadioButton("ถาดใหญ่ (+25%)");
        rbM.setToggleGroup(tg); rbL.setToggleGroup(tg);
        rbM.setSelected(true);

        VBox box = new VBox(8, rbM, rbL);
        box.setPadding(new Insets(10, 10, 10, 10));
        dlg.getDialogPane().setContent(box);

        dlg.setResultConverter(btn -> {
            if (btn == okType) {
                return rbL.isSelected() ? "L" : "M";
            }
            return null;
        });

        Optional<String> res = dlg.showAndWait();
        if (res.isEmpty()) return null;

        String size = res.get();
        double factor = size.equals("L") ? SIZE_L_PRICE_FACTOR : SIZE_M_PRICE_FACTOR;

        double newPrice = Math.round(basePizza.getPrice() * factor * 100.0) / 100.0;
        String newName  = basePizza.getName() + (size.equals("L") ? " (ถาดใหญ่)" : " (ถาดกลาง)");

        // clone แบบง่าย (ใช้ type เดิม)
        return new Product(newName, newPrice, basePizza.getType());
    }
}
