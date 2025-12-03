/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author esteb
 */
public class Usuario {

    private int id;
    private String name;
    private String email;
    private String passeword;
    private String birthDate;

    public Usuario(int id, String name, String email, String passeword, String birthDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.passeword = passeword;
        this.birthDate = birthDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasseword() {
        return passeword;
    }

    public String getBirthDate() {
        return birthDate;
    }
    
    //Setters//

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPasseword(String passeword) {
        this.passeword = passeword;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

      
}
