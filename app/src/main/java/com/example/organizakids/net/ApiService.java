package com.example.organizakids.net;

import com.example.organizakids.net.dto.*;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // Auth
    @POST("auth/registerParent")
    Call<ParentRegisterResponse> registerParent(@Body ParentRegisterRequest body);

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest body);

    @POST("auth/loginChild")
    Call<ChildLoginResponse> loginChild(@Body ChildLoginRequest body);

    @GET("profile/me")
    Call<ProfileResponse> getProfile(@Header("Authorization") String token);

    // Children (pais)
    @GET("children")
    Call<ChildrenListResponse> getChildren(@Header("Authorization") String token);

    @POST("children")
    Call<ChildUpsertResponse> createChild(@Header("Authorization") String token,
                                          @Body ChildUpsertRequest body);

    @PUT("children/{id}")
    Call<ChildUpsertResponse> updateChild(@Header("Authorization") String token,
                                          @Path("id") long id,
                                          @Body ChildUpsertRequest body);

    @DELETE("children/{id}")
    Call<BaseResponse> deleteChild(@Header("Authorization") String token,
                                   @Path("id") long id);

    // Rewards (loja)
    @GET("rewards")
    Call<RewardsListResponse> getRewards(@Header("Authorization") String token);

    @POST("/rewards")
    Call<RewardUpsertResponse> createReward(
            @Header("Authorization") String bearer,
            @Body RewardUpsertRequest body
    );

    @PUT("rewards/{id}")
    Call<RewardUpsertResponse> updateReward(@Header("Authorization") String token,
                                            @Path("id") long id,
                                            @Body RewardUpsertRequest body);

    @DELETE("rewards/{id}")
    Call<BaseResponse> deleteReward(@Header("Authorization") String token,
                                    @Path("id") long id);

    // Filhos — resgate
    @POST("me/redeem")
    Call<BaseResponse> redeem(@Header("Authorization") String token,
                              @Body RedeemRequest body);


}