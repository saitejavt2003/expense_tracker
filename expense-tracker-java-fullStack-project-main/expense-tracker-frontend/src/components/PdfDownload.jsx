import API from "../services/api";

function PdfDownload() {
  const downloadPdf = async () => {
    try {
      const now = new Date();
      const year = now.getFullYear();
      const month = now.getMonth() + 1; // JS months are 0-based

      const response = await API.get(
        `/expenses/export/pdf?year=${year}&month=${month}`,
        {
          responseType: "blob",
        }
      );

      const blob = new Blob([response.data], {
        type: "application/pdf",
      });

      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = `expense-report-${year}-${month}.pdf`;

      document.body.appendChild(link);
      link.click();
      link.remove();
    } catch (error) {
      console.error("PDF download failed:", error);
      alert("Failed to download PDF");
    }
  };

  return (
    <button
      onClick={downloadPdf}
      className="bg-red-600 text-white px-4 py-2 rounded hover:bg-red-700"
    >
      Download Monthly PDF
    </button>
  );
}

export default PdfDownload;
