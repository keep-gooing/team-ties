package com.oleshchuk.teamties.data.accounts.remote

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.data.network.adapter.MapHttpCodeToException
import com.oleshchuk.teamties.core.data.network.adapter.MapServerCodeToException
import com.oleshchuk.teamties.data.accounts.exceptions.InvalidCredentialsDataException
import com.oleshchuk.teamties.data.accounts.exceptions.LoginNotAvailableDataException
import com.oleshchuk.teamties.data.accounts.remote.dto.CreateAccountRequestDto
import com.oleshchuk.teamties.data.accounts.remote.dto.CreateAccountResponseDto
import com.oleshchuk.teamties.data.accounts.remote.dto.IsLoginAvailableResponseDto
import com.oleshchuk.teamties.data.accounts.remote.dto.SetDisplayNameRequestDto
import com.oleshchuk.teamties.data.accounts.remote.dto.SignInRequestDto
import com.oleshchuk.teamties.data.accounts.remote.dto.SignInResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

internal interface AccountsApi {

    @POST("login")
    @MapServerCodeToException("M_FORBIDDEN", InvalidCredentialsDataException::class)
    suspend fun signIn(
        @Body request: SignInRequestDto,
    ): Container.Completed<SignInResponseDto>

    @GET("register/available")
    @MapHttpCodeToException(400, LoginNotAvailableDataException::class)
    suspend fun isLoginAvailable(
        @Query("username") login: String,
    ): Container.Completed<IsLoginAvailableResponseDto>

    @POST("register")
    @MapHttpCodeToException(400, LoginNotAvailableDataException::class)
    suspend fun createAccount(
        @Body body: CreateAccountRequestDto,
        @Query("kind") kind: String = "user",
    ): Container.Completed<CreateAccountResponseDto>

    @PUT("profile/{userId}/displayname")
    suspend fun setDisplayNameAfterSignUp(
        @Path("userId") userId: String,
        @Header("Authorization") authHeaderValue: String,
        @Body body: SetDisplayNameRequestDto,
    ): Container.Completed<Unit>

}
