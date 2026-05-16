/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controllers;

import dao.BookDAO;
import dao.BorrowDAO;
import dao.StudentDAO;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Book;
import models.Borrow;
import models.Student;

public class BorrowController implements Initializable {

    @FXML private ComboBox<Integer> booksCombobox;
    @FXML private ComboBox<Integer> studentsCombobox;
    @FXML private DatePicker borrowDate;
    @FXML private DatePicker returnDate;
    @FXML private CheckBox status;
    @FXML private TableView<Borrow> table;
    @FXML private TableColumn<Borrow, Integer> borrowIdTC;
    @FXML private TableColumn<Borrow, Integer> bookIdTC;
    @FXML private TableColumn<Borrow, Integer> studentIdTC;
    @FXML private TableColumn<Borrow, LocalDate> borrowDateTC; 
    @FXML private TableColumn<Borrow, LocalDate> returnDateTC; 
    @FXML private TableColumn<Borrow, String> statusTC;      

    BookDAO bookdao = new BookDAO();
    StudentDAO studentdao = new StudentDAO();
    BorrowDAO borrowdao = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        borrowIdTC.setCellValueFactory(new PropertyValueFactory<>("borrowId"));
        bookIdTC.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        studentIdTC.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        borrowDateTC.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateTC.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        statusTC.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        List<Integer> ids = bookdao.getAllbooksids();
        booksCombobox.getItems().addAll(ids);
        
        List<Integer> student_ids = studentdao.getAllStudentsids();
        studentsCombobox.getItems().addAll(student_ids);
        
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue == null) return;
                    booksCombobox.setValue(newValue.getBookId());
                    studentsCombobox.setValue(newValue.getStudentId());
                    
                    borrowDate.setValue(newValue.getBorrowDate()); 
                    returnDate.setValue(newValue.getReturnDate());
                    
                    status.setSelected("Returned".equals(newValue.getStatus()));
                }
        );
    }    

    @FXML
    private void viewHandle(ActionEvent event) {
        List<Borrow> borrows = borrowdao.findAll();
        table.getItems().setAll(borrows);
    }

    @FXML
    private void borrowHandle(ActionEvent event) {
        if (borrowValidor()) {
            Integer book_id = booksCombobox.getSelectionModel().getSelectedItem();
            Integer student_id = studentsCombobox.getSelectionModel().getSelectedItem();
            LocalDate bd = borrowDate.getValue(); 
            
            Book book = bookdao.findById(book_id);
            Student student = studentdao.findById(student_id);
            
            Borrow b = new Borrow();
            b.setBook(book);
            b.setStudent(student);
            b.setBorrowDate(bd);
            b.setStatus("Borrowed"); 
            
            boolean success = borrowdao.insertOne(b);
            if (success) {
                clear();
                viewHandle(event);
                showInfoAlert("success", "Borrow Added Successfully");
            }
        } else {
            showWarningAlert(
                    "Invalid input",
                    "Missing Data",
                    "Please select book id , student id and borrow date"
            );
        }
    }

    @FXML
    private void returnHandle(ActionEvent event) {   
        Borrow b = table.getSelectionModel().getSelectedItem();
        if (b == null) {
            showWarningAlert("No Selection", "No Record Selected",
                    "please select a borrow record from the table");
        } else {
            if (returnDate.getValue() == null || !status.isSelected()) {
                showWarningAlert("invalid Input", "Missing data", 
                        "please select both return date and status");
            } else {
                b.setReturnDate(returnDate.getValue());
                b.setStatus("Returned"); 
                
                boolean success = borrowdao.updateOne(b);
                if (success) {
                    showInfoAlert("success", "book returned successfully");
                    clear();
                    viewHandle(event);
                }
            }
        }
    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        Borrow b = table.getSelectionModel().getSelectedItem();
        if (b == null) {
            showWarningAlert("No Selection", "No Record Selected",
                    "please select a borrow record from the table");
        } else {
            if (showConfirmationAlert("Delete Confirmation", 
                    "Are you sure",
                    "Do you want to delete this borrow record")) {
                borrowdao.deleteOne(b);
                viewHandle(event);
                clear();
            }
         }
    }

    @FXML private void borrowedBooksHandle(ActionEvent event) {
   
    List<Borrow> activeBorrows = borrowdao.findCurrentBorrowed();
    
    if (activeBorrows.isEmpty()) {
        showWarningAlert("No Data", "No Active Borrows", "There are no currently borrowed books.");
    } else {
        table.getItems().setAll(activeBorrows); 
    }
}
    @FXML private void searchbyIds(ActionEvent event) {
    
    Integer selectedBookId = booksCombobox.getValue();
    Integer selectedStudentId = studentsCombobox.getValue();

    if (selectedBookId == null || selectedStudentId == null) {
        showWarningAlert("Missing Selection", "Cannot Search", 
                "Please select both a Book ID and a Student ID to search.");
        return;
    }

    List<Borrow> results = borrowdao.searchByStudentAndBook(selectedStudentId, selectedBookId);

    if (results.isEmpty()) {
        showWarningAlert("No Results", "Not Found", "No borrow record matches the selected Student and Book IDs.");
    } else {
        table.getItems().setAll(results); 
    }
}
    
    private void showWarningAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION); 
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
   
    private boolean borrowValidor() {
        return !(booksCombobox.getValue() == null || studentsCombobox.getValue() == null || borrowDate.getValue() == null);
    }
   
    private void clear() {
        booksCombobox.setValue(null);
        studentsCombobox.setValue(null);
        borrowDate.setValue(null);
        returnDate.setValue(null);
        status.setSelected(false);
    }
   
    private boolean showConfirmationAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        java.util.Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK;
    }
}