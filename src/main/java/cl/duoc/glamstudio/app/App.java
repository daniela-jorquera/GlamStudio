package cl.duoc.glamstudio.app;

import cl.duoc.glamstudio.controller.MainController;
import cl.duoc.glamstudio.dao.MySqlClienteDAO;
import cl.duoc.glamstudio.dao.MySqlServicioDAO;
import cl.duoc.glamstudio.repository.Repository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class App extends Application {
// CONECTA A LA VISTA PRINCIPAL DE FXML QUE SE MUESTRA AL INICIAR EL CODIGO
    @Override
    public void start(Stage stage) throws Exception {
        Repository repository = new Repository(new MySqlClienteDAO(), new MySqlServicioDAO());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/cl/duoc/glamstudio/view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new MainController(repository));

        Scene scene = new Scene(loader.load(), 1100, 620);
        stage.setTitle("Glam Studio — Servicios de maquillaje");
        stage.setScene(scene);
        stage.show();
    }
}
