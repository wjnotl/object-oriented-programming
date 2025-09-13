package assignment;

public class Address {
	private String street;
	private String city;
	private String state;
	private String postalCode;
	private String country;

	public Address() {
		this("", "", "", "", "");
	}

	public Address(String street, String city, String state, String postalCode, String country) {
		this.street = street;
		this.city = city;
		this.state = state;
		this.postalCode = postalCode;
		this.country = country;
	}

	// getters
	public String getStreet() {
		return street;
	}

	public String getCity() {
		return city;
	}

	public String getState() {
		return state;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public String getCountry() {
		return country;
	}

	// methods
	public String toString() {
		return street + ", " + city + ", " + state + ", " + postalCode + ", " + country;
	}

	public static String validateStreet(String street) {
		if (street.trim().isEmpty()) {
			return "Street cannot be empty!";
		}
		if (street.length() > 500) {
			return "Street must be at most 500 characters long!";
		}
		return null;
	}

	public static String validateCity(String city) {
		if (city == null || city.trim().isEmpty()) {
			return "City cannot be empty!";
		}
		if (city.length() > 100) {
			return "City must be at most 100 characters long!";
		}
		if (!city.matches("^[a-zA-Z .'-]{2,}$")) {
			return "City contains invalid characters!";
		}
		return null;
	}

	public static String validateState(String state) {
		if (state == null || state.trim().isEmpty()) {
			return "State cannot be empty!";
		}
		if (state.length() > 100) {
			return "State must be at most 100 characters long!";
		}
		if (!state.matches("^[a-zA-Z .'-]{2,}$")) {
			return "State contains invalid characters!";
		}
		return null;
	}

	public static String validatePostalCode(String postalCode) {
		if (postalCode == null || postalCode.trim().isEmpty()) {
			return "Postal code cannot be empty!";
		}
		if (postalCode.length() > 10) {
			return "Postal code must be at most 10 characters long!";
		}
		if (!postalCode.matches("^[0-9A-Za-z -]{3,10}$")) {
			return "Invalid postal code!";
		}
		return null;
	}

	public static String validateCountry(String country) {
		if (country == null || country.trim().isEmpty()) {
			return "Country cannot be empty!";
		}
		if (country.length() > 100) {
			return "Country must be at most 100 characters long!";
		}
		if (!country.matches("^[a-zA-Z .'-]{2,}$")) {
			return "Country contains invalid characters!";
		}
		return null;
	}
}