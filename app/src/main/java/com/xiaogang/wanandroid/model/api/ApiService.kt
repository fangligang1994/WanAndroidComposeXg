package com.xiaogang.wanandroid.model.api

import com.xiaogang.wanandroid.model.bean.*
import retrofit2.http.*

/**
 * 
 */
interface ApiService {

    companion object {
        const val BASE_URL = "https://wanandroid.com"
    }

    @GET("/article/listproject/{page}/json")
    suspend fun fetchProjectList(@Path("page") page: Int): ApiResult<Pagination<Article>>

    @GET("/article/top/json")
    suspend fun fetchTopArticleList(): ApiResult<List<Article>>

    @GET("/article/list/{page}/json")
    suspend fun fetchArticleList(@Path("page") page: Int): ApiResult<Pagination<Article>>

    @GET("/user_article/list/{page}/json")
    suspend fun fetchUserArticleList(@Path("page") page: Int): ApiResult<Pagination<Article>>

    @GET("tree/json")
    suspend fun fetchArticleCategories(): ApiResult<MutableList<Category>>

    @GET("article/list/{page}/json")
    suspend fun fetchArticleListByCid(
        @Path("page") page: Int,
        @Query("cid") cid: Int
    ): ApiResult<Pagination<Article>>

    @GET("project/tree/json")
    suspend fun fetchProjectCategories(): ApiResult<MutableList<Category>>

    @GET("project/list/{page}/json")
    suspend fun fetchProjectListByCid(
        @Path("page") page: Int,
        @Query("cid") cid: Int
    ): ApiResult<Pagination<Article>>

    @GET("wxarticle/chapters/json")
    suspend fun fetchWechatCategories(): ApiResult<MutableList<Category>>

    @GET("wxarticle/list/{id}/{page}/json")
    suspend fun fetchWechatArticleList(
        @Path("page") page: Int,
        @Path("id") id: Int
    ): ApiResult<Pagination<Article>>

    @GET("navi/json")
    suspend fun fetchNavigations(): ApiResult<List<Navigation>>

    @GET("banner/json")
    suspend fun fetchBanners(): ApiResult<List<Banner>>

    @GET("hotkey/json")
    suspend fun fetchHotWords(): ApiResult<List<HotWord>>

    @GET("friend/json")
    suspend fun fetchFrequentlyWebsites(): ApiResult<List<Frequently>>

    @FormUrlEncoded
    @POST("user/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): ApiResult<UserInfo>

    @FormUrlEncoded
    @POST("user/register")
    suspend fun register(
        @Field("username") username: String,
        @Field("password") password: String,
        @Field("repassword") repassword: String
    ): ApiResult<UserInfo>

    @POST("lg/collect/{id}/json")
    suspend fun collect(@Path("id") id: Long): ApiResult<Any>

    @POST("lg/uncollect_originId/{id}/json")
    suspend fun uncollect(@Path("id") id: Long): ApiResult<Any>

    @FormUrlEncoded
    @POST("article/query/{page}/json")
    suspend fun search(
        @Field("k") keywords: String,
        @Path("page") page: Int
    ): ApiResult<Pagination<Article>>

    @FormUrlEncoded
    @POST("lg/user_article/add/json")
    suspend fun shareArticle(
        @Field("title") title: String,
        @Field("link") link: String
    ): ApiResult<Any>

    @GET("lg/coin/userinfo/json")
    suspend fun fetchPoints(): ApiResult<PointRank>

    @GET("lg/coin/list/{page}/json")
    suspend fun fetchPointsRecord(@Path("page") page: Int): ApiResult<Pagination<PointRecord>>

    @GET("coin/rank/{page}/json")
    suspend fun fetchPointsRank(@Path("page") page: Int): ApiResult<Pagination<PointRank>>

    @GET("lg/collect/list/{page}/json")
    suspend fun fetchCollectionList(@Path("page") page: Int): ApiResult<Pagination<Article>>

    @GET("user/lg/private_articles/{page}/json")
    suspend fun fetchSharedArticleList(@Path("page") page: Int): ApiResult<Shared>

    @POST("lg/user_article/delete/{id}/json")
    suspend fun deleteShare(@Path("id") id: Long): ApiResult<Any>
}