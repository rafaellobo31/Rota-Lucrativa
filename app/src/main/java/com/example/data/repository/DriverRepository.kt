package com.example.data.repository

import com.example.data.local.EarningDao
import com.example.data.local.ExpenseDao
import com.example.data.local.MileageLogDao
import com.example.data.local.RideDao
import com.example.data.model.EarningEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.MileageLogEntity
import com.example.data.model.RideEntity
import kotlinx.coroutines.flow.Flow

class DriverRepository(
    private val earningDao: EarningDao,
    private val expenseDao: ExpenseDao,
    private val mileageLogDao: MileageLogDao,
    private val rideDao: RideDao
) {
    val allEarnings: Flow<List<EarningEntity>> = earningDao.getAllEarnings()
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val allMileageLogs: Flow<List<MileageLogEntity>> = mileageLogDao.getAllMileageLogs()
    val allRides: Flow<List<RideEntity>> = rideDao.getAllRides()

    suspend fun insertEarning(earning: EarningEntity) = earningDao.insertEarning(earning)
    suspend fun deleteEarningById(id: Int) = earningDao.deleteEarningById(id)
    suspend fun deleteEarning(earning: EarningEntity) = earningDao.deleteEarning(earning)

    suspend fun insertExpense(expense: ExpenseEntity) = expenseDao.insertExpense(expense)
    suspend fun deleteExpenseById(id: Int) = expenseDao.deleteExpenseById(id)
    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)

    suspend fun getActiveWorkday(): MileageLogEntity? = mileageLogDao.getActiveWorkday()
    suspend fun insertMileageLog(log: MileageLogEntity) = mileageLogDao.insertMileageLog(log)
    suspend fun updateMileageLog(log: MileageLogEntity) = mileageLogDao.updateMileageLog(log)
    suspend fun deleteMileageLog(log: MileageLogEntity) = mileageLogDao.deleteMileageLog(log)

    suspend fun insertRide(ride: RideEntity) = rideDao.insertRide(ride)
    suspend fun deleteRideById(id: Int) = rideDao.deleteRideById(id)
    suspend fun clearAllRides() = rideDao.clearAllRides()
    suspend fun deleteRide(ride: RideEntity) = rideDao.deleteRide(ride)
}
