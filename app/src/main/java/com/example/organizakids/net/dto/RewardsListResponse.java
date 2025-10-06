package com.example.organizakids.net.dto;

import java.util.List;

public class RewardsListResponse extends BaseResponse {
    public List<RewardDto> rewards;
    public static class RewardDto {
        public long id;
        public String title;
        public String description;
        public int costPoints;
    }
}