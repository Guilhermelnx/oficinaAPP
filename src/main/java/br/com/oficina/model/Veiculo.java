package br.com.oficina.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Entity
@Table(name = "veiculos")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 7)
    private String placa;

    private String marca;

    private String modelo;

    private Integer ano;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @OneToMany(mappedBy = "veiculo")
    private List<OrdemServico> ordensServico = new ArrayList<>();

    public Veiculo() {
    }

    public Veiculo(String placa, String marca, String modelo,
                   Integer ano, Cliente cliente) {

        setPlaca(placa);
        setMarca(marca);
        setModelo(modelo);
        setAno(ano);
        setCliente(cliente);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {

        if (placa == null || placa.isBlank()) {
            throw new IllegalArgumentException(
                    "A placa do veículo é obrigatória."
            );
        }

        placa = placa.trim()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        if (!placa.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            throw new IllegalArgumentException(
                    "Formato de placa inválido."
            );
        }

        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAno() {
        return ano;
    }

    public void setAno(Integer ano) {
        this.ano = ano;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("O proprietário do veículo é obrigatório.");
        }
        if (this.cliente != null && !java.util.Objects.equals(this.cliente.getId(), cliente.getId())) {
            throw new IllegalArgumentException("O veículo já possui um proprietário.");
        }
        this.cliente = cliente;
        if (org.hibernate.Hibernate.isInitialized(cliente.getVeiculos()) && !cliente.getVeiculos().contains(this)) {
            cliente.getVeiculos().add(this);
        }
    }

    public List<OrdemServico> getOrdensServico() {
        return ordensServico;
    }
}