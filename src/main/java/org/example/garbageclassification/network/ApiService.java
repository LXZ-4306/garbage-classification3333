package org.example.garbageclassification.network;

import org.example.garbageclassification.entity.Category;  // 改为 entity
import org.example.garbageclassification.entity.GarbageItem;  // 改为 entity
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Body;
import retrofit2.http.Query;
import java.util.List;

public interface ApiService {

    // 获取头条信息
    @GET("headline")
    Call<ApiResponse> getHeadlines();

    // 获取所有分类
    @GET("categories")
    Call<List<Category>> getCategories();

    // 获取随机垃圾项（问题）
    @GET("questions/random")
    Call<List<GarbageItem>> getRandomQuestions(
            @Query("difficulty") int difficulty,
            @Query("count") int count
    );

    // 提交答案（如果需要）
    //@POST("answer")
    //Call<AnswerResponse> submitAnswer(@Body AnswerRequest request);
}