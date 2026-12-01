// Finalidade: Alinhar o CHECK de mesa.situacao ao enum situacaoMesa (LIVRE, OCUPADO).
package db.migration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

/**
 * A V1 criou o CHECK com 'OCUPADA', mas a aplicação grava 'OCUPADO'. O CHECK
 * foi declarado na coluna, sem nome, e cada banco o trata de um jeito:
 * <ul>
 * <li>MariaDB: faz parte da definição da coluna; só sai com MODIFY COLUMN.</li>
 * <li>MySQL 8: vira restrição de tabela (mesa_chk_N); sai com DROP CONSTRAINT.</li>
 * <li>H2: vira restrição de tabela (CONSTRAINT_xx); sai com DROP CONSTRAINT.</li>
 * </ul>
 * Por isso a restrição antiga é localizada pelo conteúdo.
 */
public class V2__corrigir_situacao_mesa extends BaseJavaMigration {

	@Override
	public void migrate(Context context) throws Exception {
		Connection c = context.getConnection();
		boolean mariaDb = c.getMetaData().getDatabaseProductVersion().contains("MariaDB");
		try (Statement s = c.createStatement()) {
			if (mariaDb)
				s.execute("ALTER TABLE mesa MODIFY COLUMN situacao VARCHAR(20) NOT NULL DEFAULT 'LIVRE'");
			for (String nome : checksAntigos(c))
				s.execute("ALTER TABLE mesa DROP CONSTRAINT " + nome);
			s.executeUpdate("UPDATE mesa SET situacao = 'OCUPADO' WHERE situacao = 'OCUPADA'");
			s.execute("ALTER TABLE mesa ADD CONSTRAINT ck_mesa_situacao CHECK (situacao IN ('LIVRE','OCUPADO'))");
		}
	}

	private static List<String> checksAntigos(Connection c) throws SQLException {
		String sql = """
				SELECT cc.CONSTRAINT_NAME FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc
				JOIN INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
				  ON tc.CONSTRAINT_SCHEMA = cc.CONSTRAINT_SCHEMA AND tc.CONSTRAINT_NAME = cc.CONSTRAINT_NAME
				 AND tc.CONSTRAINT_TYPE = 'CHECK'
				WHERE LOWER(tc.TABLE_NAME) = 'mesa' AND tc.CONSTRAINT_SCHEMA = ?
				  AND cc.CHECK_CLAUSE LIKE '%OCUPADA%'
				""";
		List<String> nomes = new ArrayList<>();
		try (PreparedStatement p = c.prepareStatement(sql)) {
			// MySQL/MariaDB expõem o banco como catálogo (schema nulo); H2 usa o schema (PUBLIC).
			p.setString(1, c.getSchema() != null ? c.getSchema() : c.getCatalog());
			try (ResultSet r = p.executeQuery()) {
				while (r.next())
					nomes.add(r.getString(1));
			}
		}
		return nomes;
	}
}
