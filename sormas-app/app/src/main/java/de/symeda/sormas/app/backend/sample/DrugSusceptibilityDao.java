package de.symeda.sormas.app.backend.sample;

import com.j256.ormlite.dao.Dao;

import de.symeda.sormas.app.backend.common.AbstractAdoDao;

public class DrugSusceptibilityDao extends AbstractAdoDao<DrugSusceptibility> {

	public DrugSusceptibilityDao(Dao<DrugSusceptibility, Long> innerDao) {
		super(innerDao);
	}

	@Override
	protected Class<DrugSusceptibility> getAdoClass() {
		return DrugSusceptibility.class;
	}

	@Override
	public String getTableName() {
		return DrugSusceptibility.TABLE_NAME;
	}
}
