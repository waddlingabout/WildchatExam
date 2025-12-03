package guichat;


import controllers.CommunicatorManager;
import communication.UDPChatCommunicator;
import javafx.application.Application;

import controllers.MainWindowController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import logging.LoggerClient;
import logging.decorators.LogDecoratorConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Entry point for the chat application. Loads the first view onto the stage and gets everything going.
 * 
 * @author Marre
 */
public class ChatMain extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader rootView = new FXMLLoader(getClass().getResource("/fxml/main_window.fxml"));

        Scene scene = new Scene(rootView.load());
        stage.setScene(scene);

        stage.setOnCloseRequest((WindowEvent e) -> {
            Platform.exit();
            System.exit(0);
        });

        //TODO: THIS IS A MESS
        //TODO: ERRORS

        // Gives you the possibility to reach the active controller class to do setup if you want.
        MainWindowController activeViewController = rootView.getController();

        ArrayList<String> decorators = new ArrayList<>();
        decorators.add("ConsoleLogger");
        //decorators.add("FileLogger");
        LoggerClient.init(decorators);

        activeViewController.addSubscriber(LoggerClient.getInstance());

        CommunicatorManager manager = new CommunicatorManager(activeViewController);

        activeViewController.setCommunicatorManager(manager);
        manager.switchCommunicator(new UDPChatCommunicator());


        stage.show();



    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
