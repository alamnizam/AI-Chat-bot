package com.codeturtle.infrastructure.database

import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertTrue

class DatabaseFactoryTest {
    @Test
    fun `connectToPostgres uses embedded h2 when embedded is true`() = testApplication {
        application {
            val connection = connectToPostgres(embedded = true)
            connection.use {
                assertTrue(it.metaData.url.startsWith("jdbc:h2:mem:test"))
            }
        }
    }

    @Test
    fun `connectToPostgres reads config when embedded is false`() = testApplication {
        environment {
            config = MapApplicationConfig().apply {
                put("postgres.url", "jdbc:h2:mem:pg-branch;DB_CLOSE_DELAY=-1")
                put("postgres.user", "sa")
                put("postgres.password", "")
            }
        }

        application {
            val connection = connectToPostgres(embedded = false)
            connection.use {
                assertTrue(it.metaData.url.startsWith("jdbc:h2:mem:pg-branch"))
            }
        }
    }

    @Test
    fun `runMigrations creates flyway schema history table`() = testApplication {
        application {
            val connection = connectToPostgres(embedded = true)
            connection.use {
                runMigrations(it)
                val statement = it.createStatement()
                statement.use { st ->
                    val rs = st.executeQuery("SELECT COUNT(*) FROM \"flyway_schema_history\"")
                    rs.use { rows ->
                        assertTrue(rows.next())
                    }
                }
            }
        }
    }

    @Test
    fun `configurePostgres runs with embedded setup`() = testApplication {
        application {
            configurePostgres()
        }
    }
}



