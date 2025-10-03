class Card implements PaymentMethod {
    String cardNumber;

    public Card(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public boolean validate() {
        return cardNumber != null && cardNumber.length() == 16;
    }

    public String getMaskedIdentifier() {
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
}
