
import 'dotenv/config';
import mysql from 'mysql2/promise';

const dbConfig = {
    host: process.env.DB_HOST || 'localhost',
    port: Number(process.env.DB_PORT || 3306),
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || 'admin123',
    waitForConnections: true,
    connectionLimit: 1,
};

async function migrate() {
    let connection;
    try {
        console.log('Connecting to server...');
        connection = await mysql.createConnection({
            host: dbConfig.host,
            user: dbConfig.user,
            password: dbConfig.password,
            port: dbConfig.port
        });

        const databases = ['student_portal', 'test'];
        let targetDb = null;

        for (const db of databases) {
            const [rows] = await connection.query(`SHOW DATABASES LIKE '${db}'`);
            if (rows.length > 0) {
                targetDb = db;
                break;
            }
        }

        if (!targetDb) {
            // Fallback to Env if set, or error
            if (process.env.DB_NAME) {
                targetDb = process.env.DB_NAME;
            } else {
                console.error('Could not find student_portal or test database.');
                process.exit(1);
            }
        }

        console.log(`Using database: ${targetDb} `);
        await connection.changeUser({ database: targetDb });

        const [rows] = await connection.query("SHOW COLUMNS FROM users LIKE 'firebase_uid'");
        if (rows.length > 0) {
            console.log("Column 'firebase_uid' already exists.");
        } else {
            console.log("Adding 'firebase_uid' column...");
            await connection.query("ALTER TABLE users ADD COLUMN firebase_uid VARCHAR(128) NULL, ADD INDEX (firebase_uid)");
            console.log("Column added successfully.");
        }
        await connection.end();
        process.exit(0);
    } catch (e) {
        console.error('Migration failed:', e);
        if (connection) await connection.end();
        process.exit(1);
    }
}

migrate();
