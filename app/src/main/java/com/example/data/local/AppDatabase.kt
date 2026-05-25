package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.MileageLogEntity
import com.example.data.model.RideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EarningDao {
    @Query("SELECT * FROM earnings ORDER BY date DESC")
    fun getAllEarnings(): Flow<List<EarningEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEarning(earning: EarningEntity)

    @Query("DELETE FROM earnings WHERE id = :id")
    suspend fun deleteEarningById(id: Int)

    @Delete
    suspend fun deleteEarning(earning: EarningEntity)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Int)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)
}

@Dao
interface MileageLogDao {
    @Query("SELECT * FROM mileage_logs ORDER BY date DESC")
    fun getAllMileageLogs(): Flow<List<MileageLogEntity>>

    @Query("SELECT * FROM mileage_logs WHERE isWorkdayActive = 1 LIMIT 1")
    suspend fun getActiveWorkday(): MileageLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMileageLog(log: MileageLogEntity)

    @Update
    suspend fun updateMileageLog(log: MileageLogEntity)

    @Delete
    suspend fun deleteMileageLog(log: MileageLogEntity)
}

@Dao
interface RideDao {
    @Query("SELECT * FROM rides ORDER BY timestamp DESC")
    fun getAllRides(): Flow<List<RideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideEntity)

    @Query("DELETE FROM rides WHERE id = :id")
    suspend fun deleteRideById(id: Int)

    @Query("DELETE FROM rides")
    suspend fun clearAllRides()

    @Delete
    suspend fun deleteRide(ride: RideEntity)
}

@Database(
    entities = [EarningEntity::class, ExpenseEntity::class, MileageLogEntity::class, RideEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun earningDao(): EarningDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun mileageLogDao(): MileageLogDao
    abstract fun rideDao(): RideDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "roda_lucrativa_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
