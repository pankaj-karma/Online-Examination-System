interface LoaderProps {
  text?: string;
}

const Loader = ({ text = "Loading..." }: LoaderProps) => {
  return (
    <>
      <span className="inline-flex items-center justify-center gap-2">
        <span className="h-4 w-4 animate-spin rounded-full border-2 border-white border-t-transparent" />
        <span>{text}</span>
      </span>
    </>
  );
};

export default Loader;