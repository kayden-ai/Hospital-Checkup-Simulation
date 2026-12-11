package simu.model;

import simu.framework.IEventType;

/**
 * Defines all discrete simulation event types in the hospital checkup workflow.
 */
public enum EventType implements IEventType {
	/** A new patient arrives at the hospital entrance. */
	ARRIVAL,
	/** A patient finishes service at Registration. */
	DEP_REGISTRATION,
	/** A patient finishes assessment at Nurse Triage. */
	DEP_TRIAGE,
	/** A patient finishes testing at the Laboratory. */
	DEP_LAB,
	/** A patient finishes consultation with a Doctor and is discharged. */
	DEP_DOCTOR
}