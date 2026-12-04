package br.com.oficina.util;

import br.com.oficina.model.Cliente;
import br.com.oficina.model.ItemOrdemServico;
import br.com.oficina.model.OrdemServico;
import br.com.oficina.model.Servico;
import br.com.oficina.model.StatusOS;
import br.com.oficina.model.Veiculo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ReciboUtil {

    private static final NumberFormat MOEDA_BR = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final DateTimeFormatter DATA_HORA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ReciboUtil() {
    }

    public static String gerarTextoComprovante(OrdemServico os) {
        if (os == null) {
            throw new IllegalArgumentException("Ordem de serviço inválida para emissão.");
        }

        String titulo = (os.getStatus() == StatusOS.FINALIZADO)
                ? "RECIBO DE SERVIÇOS E PEÇAS"
                : "ORÇAMENTO / ORDEM DE SERVIÇO";

        Veiculo veiculo = os.getVeiculo();
        Cliente cliente = (veiculo != null) ? veiculo.getCliente() : null;

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================================\n");
        sb.append("                   OFICINA MECÂNICA — GESTÃO                        \n");
        sb.append("                   ").append(titulo).append("\n");
        sb.append("====================================================================\n");
        sb.append("OS Nº: ").append(os.getId() != null ? os.getId() : "N/A")
                .append("   |   Status: ").append(os.getStatus().getDescricao()).append("\n");
        sb.append("Abertura: ").append(os.getDataAbertura() != null ? os.getDataAbertura().format(DATA_HORA_FMT) : "-").append("\n");
        if (os.getDataFinalizacao() != null) {
            sb.append("Finalização: ").append(os.getDataFinalizacao().format(DATA_HORA_FMT)).append("\n");
        }

        sb.append("--------------------------------------------------------------------\n");
        sb.append("CLIENTE: ").append(cliente != null ? cliente.getNome() : "-").append("\n");
        sb.append("CPF/CNPJ: ").append(cliente != null && cliente.getCpfCnpj() != null ? cliente.getCpfCnpj() : "-")
                .append("   |   Telefone: ").append(cliente != null && cliente.getTelefone() != null ? cliente.getTelefone() : "-").append("\n");

        sb.append("VEÍCULO: ").append(veiculo != null ? veiculo.getPlaca() : "-");
        if (veiculo != null) {
            sb.append(" — ").append(veiculo.getMarca() != null ? veiculo.getMarca() : "")
                    .append(" ").append(veiculo.getModelo() != null ? veiculo.getModelo() : "");
            if (veiculo.getAno() != null) {
                sb.append(" (").append(veiculo.getAno()).append(")");
            }
        }
        sb.append("\n");

        if (os.getObservacoesProblema() != null && !os.getObservacoesProblema().isBlank()) {
            sb.append("OBSERVAÇÕES: ").append(os.getObservacoesProblema()).append("\n");
        }

        sb.append("--------------------------------------------------------------------\n");
        sb.append(String.format("%-9s %-30s %5s %10s %10s%n", "TIPO", "DESCRIÇÃO", "QTD", "UNIT.", "SUBTOTAL"));
        sb.append("--------------------------------------------------------------------\n");

        for (ItemOrdemServico item : os.getItens()) {
            String tipo = item.getItemCatalogado().getTipoDescricao();
            String desc = item.getItemCatalogado().getDescricao();
            if (item.getItemCatalogado() instanceof Servico s && s.getGarantiaDias() != null && s.getGarantiaDias() > 0) {
                desc += " (Gar. " + s.getGarantiaDias() + "d)";
            }
            if (desc.length() > 30) {
                desc = desc.substring(0, 27) + "...";
            }
            sb.append(String.format(
                    "%-9s %-30s %5d %10s %10s%n",
                    tipo,
                    desc,
                    item.getQuantidade(),
                    MOEDA_BR.format(item.getValorUnitarioPraticado()),
                    MOEDA_BR.format(item.getSubtotal())
            ));
        }

        sb.append("--------------------------------------------------------------------\n");
        sb.append(String.format("%57s %10s%n", "SUBTOTAL:", MOEDA_BR.format(os.calcularSubtotal())));
        sb.append(String.format("%57s %10s%n", "DESCONTO:", MOEDA_BR.format(os.getDesconto())));
        sb.append(String.format("%57s %10s%n", "TOTAL LÍQUIDO:", MOEDA_BR.format(os.calcularValorTotal())));
        sb.append("====================================================================\n");

        return sb.toString();
    }

    public static void exportarParaArquivo(OrdemServico os, Path destino) throws IOException {
        String conteudo = gerarTextoComprovante(os);
        Files.writeString(destino, conteudo, StandardCharsets.UTF_8);
    }
}