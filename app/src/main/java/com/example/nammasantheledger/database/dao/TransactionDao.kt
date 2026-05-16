package com.example.nammasantheledger.database.dao

import androidx.room.*
import com.example.nammasantheledger.database.entity.TransactionEntity
import com.example.nammasantheledger.database.entity.BalanceTotals
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Transaction operations
 * Provides methods to interact with the transactions table
 */
@Dao
interface TransactionDao {
    
    /**
     * Insert a new transaction
     * @param transaction TransactionEntity to insert
     * @return Row ID of inserted transaction
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long
    
    /**
     * Update an existing transaction
     * @param transaction TransactionEntity with updated data
     */
    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)
    
    /**
     * Delete a transaction
     * @param transaction TransactionEntity to delete
     */
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)
    
    /**
     * Get all transactions for a specific customer
     * @param customerId ID of the customer
     * @return Flow list of transactions ordered by timestamp
     */
    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY timestamp ASC")
    fun getTransactionsByCustomerId(customerId: Long): Flow<List<TransactionEntity>>
    
    /**
     * Get all transactions across all customers
     * @return Flow list of all transactions
     */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>
    
    /**
     * Get total credit and payment amounts
     * @return Flow of total credit and payment
     */
    @Query("""
        SELECT 
            COALESCE(SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE 0 END), 0) as totalCredit,
            COALESCE(SUM(CASE WHEN type = 'PAYMENT' THEN amount ELSE 0 END), 0) as totalPayment
        FROM transactions
    """)
    fun getTotalBalances(): Flow<BalanceTotals>
    
    /**
     * Get today's credit total
     * @param startOfDay Start timestamp of today
     * @return Flow of today's credit total
     */
    @Query("""
        SELECT COALESCE(SUM(amount), 0) 
        FROM transactions 
        WHERE type = 'CREDIT' AND timestamp >= :startOfDay
    """)
    fun getTodayCredit(startOfDay: Long): Flow<Double>
    
    /**
     * Get today's payment total
     * @param startOfDay Start timestamp of today
     * @return Flow of today's payment total
     */
    @Query("""
        SELECT COALESCE(SUM(amount), 0) 
        FROM transactions 
        WHERE type = 'PAYMENT' AND timestamp >= :startOfDay
    """)
    fun getTodayPayment(startOfDay: Long): Flow<Double>
    
    /**
     * Get total outstanding balance (total credit - total payment)
     * @return Flow of outstanding amount
     */
    @Query("""
        SELECT 
            COALESCE(
                SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END),
                0
            )
        FROM transactions
    """)
    fun getTotalOutstanding(): Flow<Double>
    
    /**
     * Get transactions within a date range
     * @param startDate Start timestamp
     * @param endDate End timestamp
     * @return Flow list of transactions in range
     */
    @Query("SELECT * FROM transactions WHERE timestamp >= :startDate AND timestamp <= :endDate ORDER BY timestamp ASC")
    fun getTransactionsByDateRange(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
    
    /**
     * Get recent transactions (for home screen)
     * @param limit Number of transactions to retrieve
     * @return Flow list of recent transactions
     */
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 10): Flow<List<TransactionEntity>>
}
