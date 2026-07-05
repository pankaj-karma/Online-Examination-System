interface ErrorMessageProps {
  message: string;
}

const ErrorMessage = ({ message }: ErrorMessageProps) => {
  if (!message) {
    return null;
  }

  return (
    <div
      className="auth-error"
      role="alert"
      style={{
        color: "#dc2626",
        backgroundColor: "#fee2e2",
        border: "1px solid #fecaca",
        padding: "10px",
        borderRadius: "6px",
        marginTop: "10px",
        marginBottom: "15px",
        fontSize: "14px",
      }}
    >
      {message}
    </div>
  );
};

export default ErrorMessage;