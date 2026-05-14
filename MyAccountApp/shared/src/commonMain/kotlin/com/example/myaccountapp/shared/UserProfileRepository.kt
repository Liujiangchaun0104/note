package com.example.myaccountapp.shared

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOne
import com.example.myaccountapp.db.AppDatabase
import com.example.myaccountapp.db.UserProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class UserProfile(
    val name: String = "chuanchuan",
    val email: String = "jacobliuovo@gmail.com",
    val age: Int = 25,
    val birthDate: String = "2001-01-04",
    val phone: String = "+86 15307179629",
    val company: String = "",
    val position: String = "",
    val bio: String = ""
)

class UserProfileRepository(database: AppDatabase) {
    private val queries = database.appDatabaseQueries
    private val PROFILE_ID = "default_profile"

    suspend fun getUserProfile(): UserProfile = withContext(Dispatchers.IO) {
        try {
            val entity = queries.selectUserProfile(PROFILE_ID).executeAsOneOrNull()
            return@withContext if (entity != null) {
                UserProfile(
                    name = entity.name,
                    email = entity.email,
                    age = entity.age.toInt(),
                    birthDate = entity.birthDate,
                    phone = entity.phone,
                    company = entity.company,
                    position = entity.position,
                    bio = entity.bio
                )
            } else {
                // 如果数据库中没有数据，返回默认值
                val default = UserProfile()
                // 同时将默认值保存到数据库
                saveUserProfile(default)
                default
            }
        } catch (e: Throwable) {
            println("[DEBUG_MYACC] getUserProfile ERROR e=${e.localizedMessage}")
            return@withContext UserProfile()
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        try {
            println("[DEBUG_MYACC] saveUserProfile PRE name=${profile.name}")
            queries.insertOrUpdateUserProfile(
                id = PROFILE_ID,
                name = profile.name,
                email = profile.email,
                age = profile.age.toLong(),
                birthDate = profile.birthDate,
                phone = profile.phone,
                company = profile.company,
                position = profile.position,
                bio = profile.bio
            )
            println("[DEBUG_MYACC] saveUserProfile DONE name=${profile.name}")
        } catch (e: Throwable) {
            println("[DEBUG_MYACC] saveUserProfile ERROR e=${e.localizedMessage}")
            throw e
        }
    }

    fun getUserProfileFlow(): Flow<UserProfile> {
        return queries.selectUserProfile(PROFILE_ID)
            .asFlow()
            .mapToOne(Dispatchers.IO)
            .map { entity ->
                UserProfile(
                    name = entity.name,
                    email = entity.email,
                    age = entity.age.toInt(),
                    birthDate = entity.birthDate,
                    phone = entity.phone,
                    company = entity.company,
                    position = entity.position,
                    bio = entity.bio
                )
            }
    }
}
