package clientportaladmin.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientEventData {

	@JsonProperty("eventName")
	private String eventName;

	@JsonProperty("moduleName")
	private String moduleName;

	@JsonProperty("scheduledDate")
	private String scheduledDate;

	@JsonProperty("scheduledTime")
	private String scheduledTime;

	@JsonProperty("trainerName")
	private String trainerName;

	@JsonProperty("location")
	private String location;

	@JsonProperty("description")
	private String description;

	@JsonProperty("status")
	private String status;

	@JsonProperty("expiryDate")
	private String expiryDate;

	@JsonProperty("notes")
	private String notes;

	@JsonProperty("trainerId")
	private String trainerId;

	@JsonProperty("employeeIds")
	private java.util.List<String> employeeIds;

	public ClientEventData() {
	}

	public String getEventName() {
		return eventName;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public String getModuleName() {
		return moduleName;
	}

	public void setModuleName(String moduleName) {
		this.moduleName = moduleName;
	}

	public String getScheduledDate() {
		return scheduledDate;
	}

	public void setScheduledDate(String scheduledDate) {
		this.scheduledDate = scheduledDate;
	}

	public String getScheduledTime() {
		return scheduledTime;
	}

	public void setScheduledTime(String scheduledTime) {
		this.scheduledTime = scheduledTime;
	}

	public String getTrainerName() {
		return trainerName;
	}

	public void setTrainerName(String trainerName) {
		this.trainerName = trainerName;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getExpiryDate() { return expiryDate; }
	public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
	public String getTrainerId() { return trainerId; }
	public void setTrainerId(String trainerId) { this.trainerId = trainerId; }
	public java.util.List<String> getEmployeeIds() { return employeeIds; }
	public void setEmployeeIds(java.util.List<String> employeeIds) { this.employeeIds = employeeIds; }

	@Override
	public String toString() {
		return "ClientEventData{" +
				"eventName='" + eventName + '\'' +
				", moduleName='" + moduleName + '\'' +
				", trainerName='" + trainerName + '\'' +
				", status='" + status + '\'' +
				'}';
	}
}
