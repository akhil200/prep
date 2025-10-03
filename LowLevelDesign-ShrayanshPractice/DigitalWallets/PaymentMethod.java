interface PaymentMethod {
    boolean validate();
    String getMaskedIdentifier();
}
