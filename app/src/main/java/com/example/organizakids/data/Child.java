package com.example.organizakids.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "children")
public class Child {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "nome")
    public String nome;

    @ColumnInfo(name = "idade")
    public int idade;

    @ColumnInfo(name = "avatarUri")
    public String avatarUri;

    // ⬇️ Estes dois são essenciais pro login do filho
    @ColumnInfo(name = "familyCode")
    public String familyCode;

    @ColumnInfo(name = "pin")
    public String pin;

    public Child() {}
}