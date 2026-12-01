package uicomponents.menus;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;

public interface ContextMenuFactory {
    default ContextMenu getDefaultContextMenu() {
        MenuItem copyItem = new MenuItem("Copy Ctrl+C");
        MenuItem pasteItem = new MenuItem("Paste Ctrl+V");
        MenuItem deleteItem = new MenuItem("Delete Del");
        MenuItem appendItem = new MenuItem("Append Ctrl+A");
        MenuItem insertItem = new MenuItem("Insert Ctrl+I");

        pasteItem.setDisable(true);
        copyItem.setOnAction(e -> copy());
        pasteItem.setOnAction(e -> paste());
        deleteItem.setOnAction(e -> delete());
        appendItem.setOnAction(e -> append());
        insertItem.setOnAction(e -> insert());
 
        return new ContextMenu(copyItem, pasteItem, deleteItem, appendItem, insertItem);
    }

    default void keysListener(Node node) {
        node.setOnKeyPressed(e -> {
            if (e.isShortcutDown() && e.getCode() == KeyCode.C) {copy(); e.consume();}
            else if (e.isShortcutDown() && e.getCode() == KeyCode.V) {paste(); e.consume();}
            else if (e.getCode() == KeyCode.DELETE) {delete(); e.consume();}
            else if (e.isShortcutDown() && e.getCode() == KeyCode.A) {append(); e.consume();}
            else if (e.isShortcutDown() && e.getCode() == KeyCode.I) {insert(); e.consume();}
        });
    }

    void copy();
    void paste();
    void delete();
    void append();
    void insert();
}