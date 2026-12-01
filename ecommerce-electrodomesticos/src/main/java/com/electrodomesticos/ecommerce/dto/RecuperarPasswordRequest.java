package com.electrodomesticos.ecommerce.dto;

public class RecuperarPasswordRequest {

    private String correo;
    private String nuevaPassword;

    public RecuperarPasswordRequest() {
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getNuevaPassword() {
        return nuevaPassword;
    }

    public void setNuevaPassword(String nuevaPassword) {
        this.nuevaPassword = nuevaPassword;
    }
}
