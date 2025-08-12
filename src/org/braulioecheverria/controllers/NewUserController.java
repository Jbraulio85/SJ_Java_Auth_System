package org.braulioecheverria.controllers;

import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.braulioecheverria.dao.Conexion;
import org.braulioecheverria.models.Persona;
import org.braulioecheverria.models.Usuario;
import org.braulioecheverria.system.Main;

public class NewUserController implements Initializable{
    private Main escenarioPrincipal;
    private Persona nuevaPersona = new Persona();
    private Usuario nuevoUsuario = new Usuario();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
    }

    public Main getEscenarioPrincipal() {
        return escenarioPrincipal;
    }

    public void setEscenarioPrincipal(Main escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }
    
    @FXML
    private TextField txtNombres, txtApellidos, txtTelefono, txtUsuario;
    
    @FXML
    private PasswordField txtPassword;
    
    @FXML
    private Button btnAceptar, btnCancelar;
    
    @FXML
    public void eventoAceptar (ActionEvent event){
        agregarPersona();
        agregarUsuario(idPersona());
        Alert alerta = new Alert(AlertType.INFORMATION);
        alerta.setTitle("Formulario de registro");
        alerta.setHeaderText("Éxito");
        alerta.setContentText("Usuario registro exitosamente!!!");
        alerta.showAndWait();
        Alert alerta1 = new Alert(AlertType.WARNING, "Deseas iniciar sesión?",
                    ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> seleccion = alerta1.showAndWait();
        if(seleccion.get() == ButtonType.YES){
            escenarioPrincipal.login();
        }else{
            Alert alerta2 = new Alert(AlertType.WARNING);
            alerta2.setTitle("Formulario de registro");
            alerta2.setHeaderText("Adiós!!!");
            alerta2.setContentText("Gracias por utilizar mi program");
            alerta2.showAndWait();
            Platform.exit();
        }
    }
    
    private void agregarPersona(){
        nuevaPersona.setNombres(txtNombres.getText());
        nuevaPersona.setApellidos(txtApellidos.getText());
        nuevaPersona.setTelefono(Integer.parseInt(txtTelefono.getText()));
        try{
            PreparedStatement sp = Conexion.getInstance()
                    .getConexion()
                    .prepareCall("call sp_agregar_persona(?,?,?);");
            sp.setString(1, nuevaPersona.getNombres());
            sp.setString(2, nuevaPersona.getApellidos());
            sp.setInt(3, nuevaPersona.getTelefono());
            sp.execute();
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }
    
    public int idPersona(){
        int id = 0;
        try{
            PreparedStatement sp = Conexion.getInstance()
                    .getConexion()
                    .prepareCall("call sp_buscar_persona()");
            ResultSet rs = sp.executeQuery();
            while(rs.next()){
                id = rs.getInt(1);
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
        return id;
    }
    
    private void agregarUsuario(int idPersona){
        nuevoUsuario.setEmail(txtUsuario.getText());
        nuevoUsuario.setContrasenia(txtPassword.getText());
        try{
            PreparedStatement sp = Conexion.getInstance()
                    .getConexion()
                    .prepareCall("call sp_agregar_usuario(?,?,?)");
            sp.setString(1, nuevoUsuario.getEmail());
            sp.setString(2, nuevoUsuario.getContrasenia());
            sp.setInt(3, idPersona);
            sp.execute();
        }catch(SQLException e){
            System.out.println(e.getMessage());
        }
    }
    
    @FXML
    public void eventoCancelar (ActionEvent event){
        escenarioPrincipal.login();
    }
}
