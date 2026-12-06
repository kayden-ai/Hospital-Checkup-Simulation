package simu.model;

import simu.framework.IEventType;

public enum EventType implements IEventType {
	ARRIVAL,
	DEP_REGISTRATION,
	DEP_TRIAGE,
	DEP_LAB,
	DEP_DOCTOR
}