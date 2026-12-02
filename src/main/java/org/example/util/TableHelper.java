package org.example.util;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.function.Function;

/*
    Adds a text column to a TableView in one line, so tables can be set up in code
    instead of creating every column by hand in Scene Builder.

    Example:
    TableHelper.addColumn(bookingTable, "Guest", booking -> booking.getGuest().getName());
*/

public class TableHelper {
    public static <T> void addColumn(TableView<T> table, String title, Function<T, Object> value){
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        String.valueOf(value.apply(cell.getValue()))
                )
        );
        table.getColumns().add(column);
    }
}
