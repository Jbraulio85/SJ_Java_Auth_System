package org.braulioecheverria.controllers;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import org.braulioecheverria.models.Usuario;
import org.braulioecheverria.system.Main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.braulioecheverria.dao.Conexion;

public class LoginViewController implements Initializable{
    private Main escenarioPrincipal;
    private Usuario usuario = new Usuario();
    
    @FXML
    private Button btnAceptar, btnCancelar;
    
    @FXML
    private TextField txtUsername;
    
    @FXML
    private PasswordField txtPassword;
    
    @FXML
    private Label lblRegister;
    
    @Override
    public void initialize(URL url, ResourceBundle rb){
        
    }

    private void buscarUsuario(){
        Connection conn = Conexion.getInstance().getConexion();
        if(conn == null){
            mostrarAlerta(Alert.AlertType.ERROR,
                    "Error",
                    "Error base de datos",
                    "No fue posible conectarse a la db, revisa configuración");
        }
        
        String query = "CALL sp_buscar_usuario(?,?)";
        try(PreparedStatement sp = conn.prepareStatement(query)){
            sp.setString(1, txtUsername.getText());
            sp.setString(2, txtPassword.getText());
            ResultSet respuesta = sp.executeQuery();
            
            if(respuesta.next()){
                usuario.setEmail(respuesta.getString("email"));
                mostrarAlerta(Alert.AlertType.INFORMATION, 
                        "Inicio de sesión",
                        "Bienvenido!!!!",
                        "Bienvenido al sistema " + usuario.getEmail());
            }else{
                mostrarAlerta(Alert.AlertType.ERROR,
                        "Inicio de sesión",
                        "Error al iniciar sesión",
                        "Password ó email no existe en la db");
            }
        }catch(SQLException e){
            System.err.println("Error en la consulta a la db " + e.getMessage());
            mostrarAlerta(Alert.AlertType.ERROR,
                    "Error",
                    "Error base de datos",
                    "Ocurrió un problema al realizar la consulta");
        }
    }
    
    public void setEscenarioPrincipal(Main escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }
    
    @FXML
    private void eventoAceptar(ActionEvent event) {
        buscarUsuario();
    }
    
    @FXML
    private void eventoCancelar(ActionEvent event) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "¿Seguro que quieres salir?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> eleccion = alerta.showAndWait();
        if(eleccion.isPresent() && eleccion.get() == ButtonType.YES) Platform.exit();
    }
    
    @FXML
    private void eventoRegistrarse(MouseEvent event) {
        if(escenarioPrincipal != null){
            escenarioPrincipal.newUser();
        }else{
            mostrarAlerta(
                    Alert.AlertType.ERROR, 
                    "Error", 
                    "Formulario de registro",
                    "NO se puede mostrar el formulario de registro");
        }  
    }
    
    private void mostrarAlerta(Alert.AlertType tipo, 
            String titulo, String mensaje, String encabezado){
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
