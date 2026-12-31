package clientportaladmin.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientSupportTicketData {

	@JsonProperty("subject")
	private String subject;

	@JsonProperty("category")
	private String category;

	@JsonProperty("priority")
	private String priority;

	@JsonProperty("description")
	private String description;

	@JsonProperty("status")
	private String status;

	@JsonProperty("type")
	private String type;

	@JsonProperty("subCategory")
	private String subCategory;

	@JsonProperty("attachmentPath")
	private String attachmentPath;

	public ClientSupportTicketData() {
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getPriority() {
		return priority;
	}

	public void setPriority(String priority) {
		this.priority = priority;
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

	public String getType() { return type; }
	public void setType(String type) { this.type = type; }
	public String getSubCategory() { return subCategory; }
	public void setSubCategory(String subCategory) { this.subCategory = subCategory; }
	public String getAttachmentPath() { return attachmentPath; }
	public void setAttachmentPath(String attachmentPath) { this.attachmentPath = attachmentPath; }

	@Override
	public String toString() {
		return "ClientSupportTicketData{" +
				"subject='" + subject + '\'' +
				", category='" + category + '\'' +
				", priority='" + priority + '\'' +
				", status='" + status + '\'' +
				'}';
	}
}
