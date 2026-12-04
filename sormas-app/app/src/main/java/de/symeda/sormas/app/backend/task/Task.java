/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2018 Helmholtz-Zentrum für Infektionsforschung GmbH (HZI)
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.app.backend.task;

import static de.symeda.sormas.api.utils.FieldConstraints.CHARACTER_LIMIT_BIG;

import java.util.Collection;
import java.util.Date;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;

import com.j256.ormlite.field.DataType;
import com.j256.ormlite.field.DatabaseField;
import com.j256.ormlite.table.DatabaseTable;

import de.symeda.sormas.api.task.TaskContext;
import de.symeda.sormas.api.task.TaskPriority;
import de.symeda.sormas.api.task.TaskStatus;
import de.symeda.sormas.api.task.TaskType;
import de.symeda.sormas.api.utils.DataHelper;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.common.AbstractDomainObject;
import de.symeda.sormas.app.backend.common.DatabaseHelper;
import de.symeda.sormas.app.backend.common.UuidsJson;
import de.symeda.sormas.app.backend.contact.Contact;
import de.symeda.sormas.app.backend.environment.Environment;
import de.symeda.sormas.app.backend.event.Event;
import de.symeda.sormas.app.backend.user.User;

@Entity(name = Task.TABLE_NAME)
@DatabaseTable(tableName = Task.TABLE_NAME)
public class Task extends AbstractDomainObject {

	private static final long serialVersionUID = -2666695184163562129L;

	public static final String TABLE_NAME = "tasks";
	public static final String I18N_PREFIX = "Task";

	public static final String ASSIGNEE_REPLY = "assigneeReply";
	public static final String ASSIGNEE_USER = "assigneeUser";
	public static final String ASSIGNED_BY_USER = "assignedByUser";
	public static final String CAZE = "caze";
	public static final String CONTACT = "contact";
	public static final String CREATOR_COMMENT = "creatorComment";
	public static final String CREATOR_USER = "creatorUser";
	public static final String PRIORITY = "priority";
	public static final String DUE_DATE = "dueDate";
	public static final String SUGGESTED_START = "suggestedStart";
	public static final String EVENT = "event";
	public static final String ENVIRONMENT = "environment";
	public static final String PERCEIVED_START = "perceivedStart";
	public static final String STATUS_CHANGE_DATE = "statusChangeDate";
	public static final String TASK_CONTEXT = "taskContext";
	public static final String TASK_STATUS = "taskStatus";
	public static final String TASK_TYPE = "taskType";

	@Enumerated(EnumType.STRING)
	private TaskContext taskContext;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 4)
	private Case caze;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 4)
	private Contact contact;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 4)
	private Event event;

	@DatabaseField(foreign = true, foreignAutoRefresh = true, maxForeignAutoRefreshLevel = 4)
	private Environment environment;

	// No travel entry module in the app: the uuid is only carried through sync
	@DatabaseField
	private String travelEntryUuid;

	@Enumerated(EnumType.STRING)
	private TaskType taskType;

	@Enumerated(EnumType.STRING)
	private TaskPriority priority;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date dueDate;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date suggestedStart;

	@Enumerated(EnumType.STRING)
	private TaskStatus taskStatus;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date statusChangeDate;

	@DatabaseField(dataType = DataType.DATE_LONG, canBeNull = true)
	private Date perceivedStart;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User creatorUser;

	@Column(length = CHARACTER_LIMIT_BIG)
	private String creatorComment;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User assigneeUser;

	@Column(length = CHARACTER_LIMIT_BIG)
	private String assigneeReply;

	@DatabaseField(foreign = true, foreignAutoRefresh = true)
	private User assignedByUser;

	@DatabaseField
	private Double closedLat;
	@DatabaseField
	private Double closedLon;
	@DatabaseField
	private Float closedLatLonAccuracy;

	@Column(columnDefinition = "text")
	private String observerUsersJson;

	public TaskContext getTaskContext() {
		return taskContext;
	}

	public void setTaskContext(TaskContext taskContext) {
		this.taskContext = taskContext;
	}

	public AbstractDomainObject getAssociatedLink() {
		switch (getTaskContext()) {

		case CASE:
			return getCaze();
		case CONTACT:
			return getContact();
		case EVENT:
			return getEvent();
		case GENERAL:
			return null;
		default:
			throw new IndexOutOfBoundsException(DataHelper.toStringNullable(getTaskContext()));
		}
	}

	public Case getCaze() {
		return caze;
	}

	public void setCaze(Case caze) {
		this.caze = caze;
	}

	public Contact getContact() {
		return contact;
	}

	public void setContact(Contact contact) {
		this.contact = contact;
	}

	public Event getEvent() {
		return event;
	}

	public void setEvent(Event event) {
		this.event = event;
	}

	public Environment getEnvironment() {
		return environment;
	}

	public void setEnvironment(Environment environment) {
		this.environment = environment;
	}

	public TaskType getTaskType() {
		return taskType;
	}

	public void setTaskType(TaskType taskType) {
		this.taskType = taskType;
	}

	public Date getDueDate() {
		return dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public TaskStatus getTaskStatus() {
		return taskStatus;
	}

	public void setTaskStatus(TaskStatus taskStatus) {
		this.taskStatus = taskStatus;
	}

	public Date getStatusChangeDate() {
		return statusChangeDate;
	}

	public void setStatusChangeDate(Date statusChangeDate) {
		this.statusChangeDate = statusChangeDate;
	}

	public Date getPerceivedStart() {
		return perceivedStart;
	}

	public void setPerceivedStart(Date perceivedStart) {
		this.perceivedStart = perceivedStart;
	}

	public User getCreatorUser() {
		return creatorUser;
	}

	public void setCreatorUser(User creatorUser) {
		this.creatorUser = creatorUser;
	}

	public String getCreatorComment() {
		return creatorComment;
	}

	public void setCreatorComment(String creatorComment) {
		this.creatorComment = creatorComment;
	}

	public User getAssigneeUser() {
		return assigneeUser;
	}

	public void setAssigneeUser(User assigneeUser) {
		this.assigneeUser = assigneeUser;
	}

	public String getAssigneeReply() {
		return assigneeReply;
	}

	public void setAssigneeReply(String assigneeReply) {
		this.assigneeReply = assigneeReply;
	}

	public User getAssignedByUser() {
		return assignedByUser;
	}

	public void setAssignedByUser(User assignedByUser) {
		this.assignedByUser = assignedByUser;
	}

	public TaskPriority getPriority() {
		return priority;
	}

	public void setPriority(TaskPriority priority) {
		this.priority = priority;
	}

	public Date getSuggestedStart() {
		return suggestedStart;
	}

	public void setSuggestedStart(Date suggestedStart) {
		this.suggestedStart = suggestedStart;
	}

	public Double getClosedLat() {
		return closedLat;
	}

	public void setClosedLat(Double closedLat) {
		this.closedLat = closedLat;
	}

	public Double getClosedLon() {
		return closedLon;
	}

	public void setClosedLon(Double closedLon) {
		this.closedLon = closedLon;
	}

	@Override
	public String getI18nPrefix() {
		return I18N_PREFIX;
	}

	public Float getClosedLatLonAccuracy() {
		return closedLatLonAccuracy;
	}

	public void setClosedLatLonAccuracy(Float closedLatLonAccuracy) {
		this.closedLatLonAccuracy = closedLatLonAccuracy;
	}

	public String getTravelEntryUuid() {
		return travelEntryUuid;
	}

	public void setTravelEntryUuid(String travelEntryUuid) {
		this.travelEntryUuid = travelEntryUuid;
	}

	public String getObserverUsersJson() {
		return observerUsersJson;
	}

	public void setObserverUsersJson(String observerUsersJson) {
		this.observerUsersJson = observerUsersJson;
	}

	@Transient // Needed for merge logic
	public List<String> getObserverUserUuids() {
		return UuidsJson.fromJson(observerUsersJson);
	}

	public void setObserverUserUuids(Collection<String> observerUserUuids) {
		this.observerUsersJson = UuidsJson.toSortedJson(observerUserUuids);
	}

	@Transient
	public List<User> getObserverUsers() {
		return UuidsJson.resolve(observerUsersJson, DatabaseHelper.getUserDao());
	}
}
