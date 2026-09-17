package com.oleshchuk.teamties.data.directory.remote

import com.oleshchuk.teamties.data.directory.remote.dto.EmployeeDto
import retrofit2.http.GET
import retrofit2.http.Path

internal interface DirectoryApi {

    @GET("api/directory")
    suspend fun getEmployees(): List<EmployeeDto>

    @GET("api/directory/{id}")
    suspend fun getEmployee(@Path("id") id: String): EmployeeDto

}
