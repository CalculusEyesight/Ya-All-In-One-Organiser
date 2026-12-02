package xv2.bdm;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import uicomponents.boxes.HBoxFactory;
import uicomponents.menus.ContextMenuFactory;
import uicomponents.panes.TabPaneFactory;
import xv2.bdm.ui.Animation;
import xv2.bdm.ui.Camera;
import xv2.bdm.ui.Effects;
import xv2.bdm.ui.Main;
import xv2.bdm.ui.Miscellaneous;
import xv2.bdm.ui.Pushback;
import xv2.bdm.ui.Sound;
import xv2.bdm.ui.Unknown;

public class BdmUi implements ContextMenuFactory, HBoxFactory, TabPaneFactory  {
    public ListView<Bdm> listView = createListView();
    private Bdm currentEntry;
    private Bdm container;
    private int tabIndex = 0;
    private int currentIndex = 0;
    private Unknown unknown = new Unknown();
    private Animation animation = new Animation();
    private Camera camera = new Camera();
    private Effects effects = new Effects();
    private Sound sound = new Sound();
    private Main main = new Main();
    private Miscellaneous miscellaneous = new Miscellaneous();
    private Pushback pushback = new Pushback();
    private TabPane subTabPane = createSubTabPane();
    private TabPane tabPane = createTabPane();
    
    public HBox createHBox() {
        HBox hBox = new HBox(listView, tabPane);
        HBox.setHgrow(tabPane, Priority.ALWAYS);
        tabPane.setDisable(true);
        return hBox;
    }

    private ListView<Bdm> createListView() {
        ListView<Bdm> listView = new ListView<>();
        keysListener(listView);

        listView.setContextMenu(getDefaultContextMenu());
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) return;

            if (oldValue == null) {
                tabPane.setDisable(false);
            }

            currentEntry = newValue;
            currentIndex = listView.getItems().indexOf(currentEntry);
            updateItems();
        });

        return listView;
    }

    public TabPane createTabPane() {
        Tab defaultTab = createTab("0: Default", false);
        Tab counterHitFrontTab = createTab("1: Counter Hit (Front)", false);
        Tab primaryKnockbackTab = createTab("2: Primary Knockback", false);
        Tab backTab = createTab("3: Back", false);
        Tab groundImpactTab = createTab("4: Ground Impact",false);
        Tab guardingTab = createTab("5: Guarding", false);
        Tab stumbleTab = createTab("6: Stumble", false);
        Tab counterHitBackTab = createTab("7: Counter Hit (Back)", false);
        Tab floatingKnockbackTab = createTab("8: Floating Knockback", false);
        Tab lyingOnGroundTab = createTab("9: Lying On Ground", false);

        TabPane tabPane = new TabPane(defaultTab, counterHitFrontTab, 
            primaryKnockbackTab, backTab, 
            groundImpactTab, guardingTab,
            stumbleTab, counterHitBackTab,
            floatingKnockbackTab, lyingOnGroundTab
        );

        tabPane.getSelectionModel().selectedIndexProperty().addListener((obsevable, oldValue, newValue) -> {
            if (listView.getSelectionModel().getSelectedIndex() < 0 || tabPane.getSelectionModel().getSelectedIndex() < 0) return;

            tabIndex = newValue.intValue();
            tabPane.getTabs().get(oldValue.intValue()).setContent(null);
            tabPane.getTabs().get(tabIndex).setContent(subTabPane);
            updateItems();
        });

        tabPane.getTabs().get(0).setContent(subTabPane);
        return tabPane;
    }

    private TabPane createSubTabPane() {
        Tab mainTab = createTab("Main", main.getVBox(), false);
        Tab animationTab = createTab("Animation", animation.getVBox(), false);
        Tab soundTab = createTab("Sound", sound.getVBox(), false);
        Tab effectsTab = createTab("Effects", effects.createScrollPane(), false);
        Tab pushbackStunKnockbacTab = createTab("Pushback/Stun/Knockback", pushback.getVBox(), false);
        Tab cameraTab = createTab("Camera", camera.getVBox(), false);
        Tab miscTab = createTab("Misc", miscellaneous.getVBox(), false);
        Tab unknownTab = createTab("Unknown", unknown.getVBox(), false);

        return new TabPane(mainTab, animationTab,
            soundTab, effectsTab,
            pushbackStunKnockbacTab, cameraTab,
            miscTab, unknownTab
        );
    }

    @Override
    public void copy() {
        MenuItem paste = listView.getContextMenu().getItems().get(1);
        if (paste.isDisable()) {
            paste.setDisable(false);
        }
        container = new Bdm(currentEntry);
    }

    @Override
    public void paste() {
        container.setEntry(currentEntry.getEntry());
        listView.getItems().set(listView.getItems().indexOf(currentEntry), new Bdm(container));
        listView.refresh();
    }

    @Override
    public void delete() {
        if (listView.getItems().size() == 1) return;

        listView.getItems().remove(currentEntry);
        int startIndex = currentIndex == 0 ? currentIndex : currentIndex + 1;
        for (int i = startIndex; i < listView.getItems().size(); i++) {
            listView.getItems().get(i).setEntry(listView.getItems().get(i).getEntry() - 1);
        }

        listView.refresh();
    }

    @Override
    public void append() {
        listView.getItems().add(currentIndex + 1, new Bdm(currentEntry.getEntry() + 1));
        for (int i = currentIndex + 2; i < listView.getItems().size(); i++) {
            listView.getItems().get(i).setEntry(listView.getItems().get(i).getEntry() + 1);
        }

        listView.refresh();
    }

    @Override
    public void insert() {
        listView.getItems().add(currentIndex, new Bdm(currentEntry.getEntry()));
        for (int i = currentIndex + 1; i < listView.getItems().size(); i++) {
            listView.getItems().get(i).setEntry(listView.getItems().get(i).getEntry() + 1);
        }

        listView.refresh();
    }

    private void updateItems() {
        animation.setBdmEntry(currentEntry.subEntries[tabIndex]);
        main.setBdmEntry(currentEntry.subEntries[tabIndex]);
        camera.setBdmEntry(currentEntry.subEntries[tabIndex]);
        sound.setBdmEntry(currentEntry.subEntries[tabIndex]);
        effects.setBdmEntry(currentEntry.subEntries[tabIndex]);
        unknown.setBdmEntry(currentEntry.subEntries[tabIndex]);
        miscellaneous.setBdmEntry(currentEntry.subEntries[tabIndex]);
        pushback.setBdmEntry(currentEntry.subEntries[tabIndex]);
    }
}