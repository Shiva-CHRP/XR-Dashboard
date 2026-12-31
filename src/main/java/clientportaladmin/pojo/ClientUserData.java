package clientportaladmin.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientUserData {

	@JsonProperty("fullName")
	private String fullName;

	@JsonProperty("employeeId")
	private String employeeId;

	@JsonProperty("email")
	private String email;

	@JsonProperty("role")
	private String role;

	@JsonProperty("department")
	private String department;

	@JsonProperty("designation")
	private String designation;

	@JsonProperty("contractorName")
	private String contractorName;

	@JsonProperty("employeeType")
	private String employeeType;

	@JsonProperty("status")
	private String status;

	@JsonProperty("phone")
	private String phone;

	@JsonProperty("gender")
	private String gender;

	@JsonProperty("emailResults")
	private Boolean emailResults;

	@JsonProperty("plant")
	private String plant;

	@JsonProperty("area")
	private String area;

	@JsonProperty("division")
	private String division;

	@JsonProperty("category")
	private String category;

	@JsonProperty("village")
	private String village;

	@JsonProperty("taluka")
	private String taluka;

	@JsonProperty("district")
	private String district;

	@JsonProperty("state")
	private String state;

	public ClientUserData() {
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getContractorName() {
		return contractorName;
	}

	public void setContractorName(String contractorName) {
		this.contractorName = contractorName;
	}

	public String getEmployeeType() {
		return employeeType;
	}

	public void setEmployeeType(String employeeType) {
		this.employeeType = employeeType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getGender() { return gender; }
	public void setGender(String gender) { this.gender = gender; }
	public Boolean getEmailResults() { return emailResults; }
	public void setEmailResults(Boolean emailResults) { this.emailResults = emailResults; }
	public String getPlant() { return plant; }
	public void setPlant(String plant) { this.plant = plant; }
	public String getArea() { return area; }
	public void setArea(String area) { this.area = area; }
	public String getDivision() { return division; }
	public void setDivision(String division) { this.division = division; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getVillage() { return village; }
	public void setVillage(String village) { this.village = village; }
	public String getTaluka() { return taluka; }
	public void setTaluka(String taluka) { this.taluka = taluka; }
	public String getDistrict() { return district; }
	public void setDistrict(String district) { this.district = district; }
	public String getState() { return state; }
	public void setState(String state) { this.state = state; }

	@Override
	public String toString() {
		return "ClientUserData{" +
				"fullName='" + fullName + '\'' +
				", employeeId='" + employeeId + '\'' +
				", email='" + email + '\'' +
				", role='" + role + '\'' +
				", department='" + department + '\'' +
				", employeeType='" + employeeType + '\'' +
				'}';
	}
}
