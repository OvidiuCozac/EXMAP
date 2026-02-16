package view.gui;

import controller.Controller;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import adt.*;
import statements.*;
import types.*;
import values.*;
import expressions.*;
import repo.Repository;
// import view.RunExample; // Not needed if we use PrgState directly

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SelectWindowController {
    @FXML private ListView<IStmt> programListView;
    @FXML private Button runButton;

    @FXML
    public void initialize() {
        programListView.setItems(FXCollections.observableArrayList(getExamples()));
    }

    @FXML
    private void handleRun() {
        IStmt selectedStmt = programListView.getSelectionModel().getSelectedItem();
        if (selectedStmt == null) {
            new Alert(Alert.AlertType.ERROR, "Please select a program!").showAndWait();
            return;
        }

        try {
            // 1. Mandatory TypeChecking
            selectedStmt.typecheck(new MyDictionary<>());

            // 2. Create PrgState and Controller
            PrgState initialPrg = new PrgState(
                    new MyStack<>(),
                    new MyDictionary<>(),
                    new MyList<>(),
                    new MyFileTable(),
                    new MyHeap<>(),
                    selectedStmt
            );

            // Note: Ensure your Repository constructor matches this.
            // If it requires a file path, valid syntax is new Repository(initialPrg, "log.txt");
            Repository repo = new Repository(initialPrg, "gui_log.txt");
            Controller controller = new Controller(repo);

            // 3. Load Main Window
            // IMPORTANT: The path must match where your FXML file is located in 'resources'
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/gui/MainWindow.fxml"));
            Parent root = loader.load();

            // 4. Pass Controller to Main Window
            MainWindowController mainCtrl = loader.getController();
            mainCtrl.setController(controller);

            Stage stage = new Stage();
            stage.setTitle("Interpreter Execution");
            stage.setScene(new Scene(root, 1000, 700));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    private List<IStmt> getExamples() {
        List<IStmt> examples = new ArrayList<>();

        // Example 1: int v; v=2; Print(v)
        examples.add(new CompStmt(new VarDeclStmt("v", new IntType()),
                new CompStmt(new AssignStmt("v", new ValueExp(new IntValue(2))), new PrintStmt(new VarExp("v")))));

        // Example 2: The FOR Statement (Problem 1)
        // Ref int a; new(a,20); (for(v=0;v<3;v=v+1) fork(print(v);v=v*rh(a))); print(rh(a))
        // Example 2: The FOR Statement (Problem 1)
// Ref int a; new(a,20); (for(v=0;v<3;v=v+1) fork(print(v);v=v*rh(a))); print(rh(a))
        IStmt forExample = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())), // Ref int a;
                new CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(20))), // new(a,20);
                        new CompStmt(
                                // The FOR loop
                                new ForStmt("v",
                                        new ValueExp(new IntValue(0)),
                                        new ValueExp(new IntValue(3)),
                                        new ArithExp('+', new VarExp("v"), new ValueExp(new IntValue(1))),
                                        new ForkStmt(
                                                new CompStmt(
                                                        new PrintStmt(new VarExp("v")),
                                                        new AssignStmt("v", new ArithExp('*', new VarExp("v"), new ReadHeapExp(new VarExp("a"))))
                                                )
                                        )
                                ),
                                // The final print statement OUTSIDE the loop
                                new PrintStmt(new ReadHeapExp(new VarExp("a"))) // print(rh(a))
                        )
                )
        );
        examples.add(forExample);

        IStmt exCondAssign = new CompStmt(new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(new VarDeclStmt("b", new RefType(new IntType())),
                        new CompStmt(new VarDeclStmt("v", new IntType()),
                                new CompStmt(new NewStmt("a", new ValueExp(new IntValue(0))),
                                        new CompStmt(new NewStmt("b", new ValueExp(new IntValue(0))),
                                                new CompStmt(new WriteHeapStmt("a", new ValueExp(new IntValue(1))),
                                                        new CompStmt(new WriteHeapStmt("b", new ValueExp(new IntValue(2))),
                                                                new CompStmt(new CondAssignStmt("v",
                                                                        new RelationalExp("<", new ReadHeapExp(new VarExp("a")), new ReadHeapExp(new VarExp("b"))),
                                                                        new ValueExp(new IntValue(100)),
                                                                        new ValueExp(new IntValue(200))),
                                                                        new CompStmt(new PrintStmt(new VarExp("v")),
                                                                                new CompStmt(new CondAssignStmt("v",
                                                                                        new RelationalExp(">",
                                                                                                new ArithExp('-', new ReadHeapExp(new VarExp("b")), new ValueExp(new IntValue(2))),
                                                                                                new ReadHeapExp(new VarExp("a"))),
                                                                                        new ValueExp(new IntValue(100)),
                                                                                        new ValueExp(new IntValue(200))),
                                                                                        new PrintStmt(new VarExp("v"))
                                                                                )
                                                                        )
                                                                )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
        examples.add(exCondAssign);

        IStmt switchExample = new CompStmt(new VarDeclStmt("a", new IntType()),
                new CompStmt(new VarDeclStmt("b", new IntType()),
                        new CompStmt(new VarDeclStmt("c", new IntType()),
                                new CompStmt(new AssignStmt("a", new ValueExp(new IntValue(1))),
                                        new CompStmt(new AssignStmt("b", new ValueExp(new IntValue(2))),
                                                new CompStmt(new AssignStmt("c", new ValueExp(new IntValue(5))),
                                                        new CompStmt(
                                                                new SwitchStmt(
                                                                        // 1. The main expression: switch(a*10)
                                                                        new ArithExp('*', new VarExp("a"), new ValueExp(new IntValue(10))),

                                                                        // 2. Case 1 expression: (b*c)
                                                                        new ArithExp('*', new VarExp("b"), new VarExp("c")),

                                                                        // 3. Case 2 expression: (10)
                                                                        new ValueExp(new IntValue(10)),

                                                                        // 4. Case 1 statement: print(a); print(b)
                                                                        new CompStmt(new PrintStmt(new VarExp("a")), new PrintStmt(new VarExp("b"))),

                                                                        // 5. Case 2 statement: print(100); print(200)
                                                                        new CompStmt(new PrintStmt(new ValueExp(new IntValue(100))), new PrintStmt(new ValueExp(new IntValue(200)))),

                                                                        // 6. Default statement: print(300)
                                                                        new PrintStmt(new ValueExp(new IntValue(300)))
                                                                ),
                                                                // Final print(300) outside the switch
                                                                new PrintStmt(new ValueExp(new IntValue(300)))
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
        examples.add(switchExample);


        return examples;
    }
}