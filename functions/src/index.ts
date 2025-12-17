import {onCall} from "firebase-functions/v2/https";
import * as logger from "firebase-functions/logger";
import * as nodemailer from "nodemailer";

type TicketItem = {
  name: string;
  quantity: number;
  subtotal: number;
};

type SendTicketData = {
  email: string;
  customerName: string;
  items: TicketItem[];
  totalAmount: number;
};

const transporter = nodemailer.createTransport({
  service: "gmail",
  auth: {
    user: "aaroncabrera046@gmail.com",
    pass: "hxcguxljenvwiczx",
  },
});

export const sendTicketEmail = onCall(async (request) => {
  const {
    email,
    customerName,
    items,
    totalAmount,
  } = request.data as SendTicketData;

  if (!email) {
    throw new Error("No se proporcionó correo");
  }

  const itemsHtml = items
    .map(
      (item) => `
<tr>
  <td style="padding:8px;border-bottom:1px solid #ddd;">
    ${item.name}
  </td>
  <td style="padding:8px;border-bottom:1px solid #ddd;text-align:center;">
    ${item.quantity}
  </td>
  <td style="padding:8px;border-bottom:1px solid #ddd;text-align:right;">
    $${item.subtotal.toFixed(2)}
  </td>
</tr>
`
    )
    .join("");

  const mailOptions = {
    from: "aaroncabrera046@gmail.com",
    to: email,
    subject: `Ticket de compra - ${customerName}`,
    html: `
<div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;
padding:20px;background:#f9f9f9;border-radius:8px;">
  <h2 style="color:#333;">
    Gracias por tu compra, ${customerName}
  </h2>

  <table style="width:100%;border-collapse:collapse;margin-top:16px;">
    <thead>
      <tr>
        <th style="text-align:left;border-bottom:2px solid #333;">
          Producto
        </th>
        <th style="text-align:center;border-bottom:2px solid #333;">
          Cantidad
        </th>
        <th style="text-align:right;border-bottom:2px solid #333;">
          Subtotal
        </th>
      </tr>
    </thead>
    <tbody>
      ${itemsHtml}
    </tbody>
  </table>

  <h3 style="text-align:right;margin-top:20px;">
    Total: $${totalAmount.toFixed(2)}
  </h3>

  <p style="color:#777;margin-top:24px;">
    Gracias por tu preferencia
  </p>
</div>
`,
  };

  try {
    await transporter.sendMail(mailOptions);
    logger.info("Correo enviado correctamente", {email});
    return {success: true};
  } catch (error) {
    logger.error("Error al enviar correo", error);
    throw new Error("No se pudo enviar el correo");
  }
});

