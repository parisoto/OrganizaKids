package com.example.organizakids.net.dto;
public class ParentRegisterRequest {
    public String name; public String email; public String password;
    public String familyCode; // opcional (pode vir vazio que o servidor gera)
    public String pin;        // opcional
}