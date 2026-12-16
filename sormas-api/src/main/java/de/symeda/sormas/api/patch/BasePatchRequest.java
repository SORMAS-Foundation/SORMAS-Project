package de.symeda.sormas.api.patch;

import java.io.Serializable;

import javax.validation.constraints.NotNull;

/**
 * Keeps default in sync.
 */
public abstract class BasePatchRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	protected boolean patchedInCaseOfFailures = false;

	@NotNull
	protected DataReplacementStrategy replacementStrategy = DataReplacementStrategy.IF_NOT_ALREADY_PRESENT;

	@NotNull
	protected EmptyValueBehavior emptyValueBehavior = EmptyValueBehavior.IGNORE;

	/**
	 * Copies the shared patch settings from the supplied request into this request.
	 */
	public BasePatchRequest setBaseConfigFields(BasePatchRequest request) {
		this.patchedInCaseOfFailures = request.isPatchedInCaseOfFailures();
		this.replacementStrategy = request.getReplacementStrategy();
		this.emptyValueBehavior = request.getEmptyValueBehavior();
		return this;
	}

	public boolean isPatchedInCaseOfFailures() {
		return patchedInCaseOfFailures;
	}

	public DataReplacementStrategy getReplacementStrategy() {
		return replacementStrategy;
	}

	public EmptyValueBehavior getEmptyValueBehavior() {
		return emptyValueBehavior;
	}
}
