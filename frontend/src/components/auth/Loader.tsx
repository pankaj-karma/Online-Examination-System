interface LoaderProps {
  text?: string;
}

const Loader = ({ text = "Loading..." }: LoaderProps) => {
  return (
    <span
      style={{
        display: "inline-flex",
        alignItems: "center",
        justifyContent: "center",
        gap: "8px",
      }}
    >
      <span
        style={{
          width: "14px",
          height: "14px",
          border: "2px solid #ffffff",
          borderTopColor: "transparent",
          borderRadius: "50%",
          display: "inline-block",
          animation: "spin 0.8s linear infinite",
        }}
      />
      <span>{text}</span>

      <style>
        {`
          @keyframes spin {
            from {
              transform: rotate(0deg);
            }
            to {
              transform: rotate(360deg);
            }
          }
        `}
      </style>
    </span>
  );
};

export default Loader;