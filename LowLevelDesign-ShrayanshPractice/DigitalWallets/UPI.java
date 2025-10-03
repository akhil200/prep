class UPI implements PaymentMethod {
    String upiId;

    public UPI(String upiId) {
        this.upiId = upiId;
    }

    public boolean validate() {
        return upiId != null && upiId.contains("@");
    }

    public String getMaskedIdentifier() {
        return upiId;
    }
}
