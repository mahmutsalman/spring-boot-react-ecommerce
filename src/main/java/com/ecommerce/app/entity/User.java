package com.ecommerce.app.entity;

public class User {

    private Long id;
    private String username;
    private String password;


    public void setId(Long id){
        this.id=id;
    }

    public Long getId(){
        return this.id;
    }

}
