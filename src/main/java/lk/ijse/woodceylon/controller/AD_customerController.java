package lk.ijse.woodceylon.controller;

import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyEvent;
import lk.ijse.woodceylon.dto.CustomerDTO;
import lk.ijse.woodceylon.model.CustomerModel;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import lk.ijse.woodceylon.App;

public class AD_customerController implements Initializable {

    @FXML
    private TextField idField, customerName, customerNumber, customerEmail, customerAddress;
    @FXML
    private TableView<CustomerDTO> tableCustomer;
    @FXML
    private TableColumn<CustomerDTO, Integer> colId;
    @FXML
    private TableColumn<CustomerDTO, String> colName, colNumber, colEmail, colAddress;

    private final CustomerModel customerModel = new CustomerModel();
    private final ObservableList<CustomerDTO> customerList = FXCollections.observableArrayList();

    private final String CUS_ID_REGEX = "^[1-9][0-9]*$";
    private final String CUS_NAME_REGEX = "^[A-Za-z. ]{3,100}$";
    private final String CUS_PHONE_REGEX = "^07[0-9]{8}$";
    private final String CUS_EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private final String CUS_ADDRESS_REGEX = "^[A-Za-z0-9 ,./-]{5,200}$";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Table columns mapping
        colId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNumber.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));

        loadAllCustomers(); 

        
        tableCustomer.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                idField.setText(String.valueOf(newSelection.getCustomerId()));
                customerName.setText(newSelection.getName());
                customerNumber.setText(newSelection.getPhone());
                customerEmail.setText(newSelection.getEmail());
                customerAddress.setText(newSelection.getAddress());
            }
        });
    }

    
    private void loadAllCustomers() {

        try {
            customerList.clear();
            customerList.addAll(customerModel.getAllCustomer()); 
            tableCustomer.setItems(customerList);
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Failed to load customers: " + e.getMessage()).show();
        }
    }

    @FXML
    void handleCustomerUpdate(ActionEvent event) {
        try {
            CustomerDTO dto = new CustomerDTO(
                    Integer.parseInt(idField.getText()),
                    customerName.getText(),
                    customerNumber.getText(),
                    customerEmail.getText(),
                    customerAddress.getText()
            );

            String result = customerModel.updateCustomer(dto);
            new Alert(Alert.AlertType.INFORMATION, result).show();
            loadAllCustomers();
            clearFields();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Update Failed: " + e.getMessage()).show();
        }
    }

    @FXML
    private void saveCustomer() {
        try {
            String name = customerName.getText().trim();
            String number = customerNumber.getText().trim();
            String email = customerEmail.getText().trim();
            String address = customerAddress.getText().trim();

            if (!name.matches(CUS_NAME_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid Customer Name").show();
                return;
            }

            if (!number.matches(CUS_PHONE_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid Customer Number").show();
                return;
            }

            if (!email.matches(CUS_EMAIL_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid Customer Email").show();
                return;
            }

            if (!address.matches(CUS_ADDRESS_REGEX)) {
                new Alert(Alert.AlertType.ERROR, "Invalid Customer Address").show();
                return;
            }

            CustomerDTO customerDTO = new CustomerDTO(
                    name,
                    number,
                    email,
                    address
            );

            boolean result = customerModel.addCustomer(customerDTO);

            if (result) {
                new Alert(Alert.AlertType.INFORMATION, "Customer Added Successfully !").show();
                loadAllCustomers();
                clearFields();
            } else {
                new Alert(Alert.AlertType.ERROR, "Customer not Saved !").show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleCustomerDelete(ActionEvent event) {
        String idText = idField.getText().trim();

        if (idText.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please enter a Customer ID to delete").show();
            return;
        }

        try {
            int customerId = Integer.parseInt(idText);
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete customer ID: " + customerId + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirm Delete");

            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {

                String result = customerModel.deleteCustomer(customerId);

                new Alert(Alert.AlertType.INFORMATION, result).show();

                loadAllCustomers();
                clearFields();
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.WARNING, "Customer ID must be a valid number").show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Delete Failed: " + e.getMessage()).show();
            e.printStackTrace();
        }
    }

    @FXML
    void handleCustomerReset(ActionEvent event) {
        clearFields();
    }

    @FXML
    void handleSearchCustomer(KeyEvent event) {
        String idText = idField.getText().trim();

        if (idText.isEmpty()) {
            clearCustomerFields();
            return;
        }

        try {
            int customerId = Integer.parseInt(idText);

            CustomerDTO dto = customerModel.searchCustomer(customerId);

            if (dto != null) {
                customerName.setText(dto.getName() != null ? dto.getName() : "");
                customerNumber.setText(dto.getPhone() != null ? dto.getPhone() : "");
                customerEmail.setText(dto.getEmail() != null ? dto.getEmail() : "");
                customerAddress.setText(dto.getAddress() != null ? dto.getAddress() : "");
            } else {
                clearCustomerFields();

            }
        } catch (NumberFormatException e) {
            clearCustomerFields();

        } catch (Exception e) {
            clearCustomerFields();
            e.printStackTrace();
        }
    }

    private void clearCustomerFields() {
        customerName.setText("");
        customerNumber.setText("");
        customerEmail.setText("");
        customerAddress.setText("");
    }


    private void clearFields() {
        idField.clear();
        customerName.clear();
        customerNumber.clear();
        customerEmail.clear();
        customerAddress.clear();
    }

    @FXML
    private void handlePrintCustomer(ActionEvent evnet) {

        try {
            customerModel.printReport();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Something Went Wrong !").show();
            e.printStackTrace();

        }

    }

}
