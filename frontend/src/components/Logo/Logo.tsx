import logoFull from "../../assets/brand/testnexus-logo.png";

interface LogoFullProps {
  width?: number;
  height?: number;
  className?: string;
}

export const LogoFull = ({
  width = 220,
  height,
  className = "",
}: LogoFullProps) => {
  return (
    <img
      src={logoFull}
      alt="TestNexus Logo"
      width={width}
      height={height}
      className={className}
      style={{
        display: "block",
        margin: "0 auto 20px",
        objectFit: "contain",
      }}
    />
  );
};

export default LogoFull;