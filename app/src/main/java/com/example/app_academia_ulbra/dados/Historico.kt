package com.example.app_academia_ulbra.dados

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// Histórico de treinos concluídos: fica salvo no celular com o Room,
// então continua lá mesmo sem internet ou depois de fechar o app.

// cada linha da tabela é um treino que o aluno marcou como feito
@Entity(tableName = "treinos_concluidos")
data class TreinoConcluido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alunoId: Int,
    val diaSemana: String,
    val quantidadeExercicios: Int,
    val concluidoEm: Long = System.currentTimeMillis()
)

@Dao
interface TreinoConcluidoDao {
    // Flow: a tela se atualiza sozinha quando a tabela muda
    @Query("SELECT * FROM treinos_concluidos WHERE alunoId = :alunoId ORDER BY concluidoEm DESC")
    fun listar(alunoId: Int): Flow<List<TreinoConcluido>>

    @Insert
    suspend fun inserir(treino: TreinoConcluido)

    @Delete
    suspend fun apagar(treino: TreinoConcluido)
}

@Database(entities = [TreinoConcluido::class], version = 1)
abstract class BancoHistorico : RoomDatabase() {
    abstract fun treinosConcluidos(): TreinoConcluidoDao

    companion object {
        @Volatile
        private var instancia: BancoHistorico? = null

        // um único banco para o app inteiro
        fun get(context: Context): BancoHistorico = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, BancoHistorico::class.java, "historico.db")
                .build()
                .also { instancia = it }
        }
    }
}
