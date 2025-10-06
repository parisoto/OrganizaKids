package com.example.organizakids.net.dto;

import java.util.List;

public class ChildrenListResponse extends BaseResponse {
    public List<ChildDto> children;

    public static class ChildDto {
        public long id;
        public String name;
        public int age;
        public String avatarUri;
        public String pin; // se o backend devolver
    }
}