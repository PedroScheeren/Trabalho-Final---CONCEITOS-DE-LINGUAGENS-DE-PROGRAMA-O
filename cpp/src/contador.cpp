// Contador de linhas, palavras e caracteres - versão C++ (RAII)
// Uso: contador [--trace] arquivo1 [arquivo2 ...]

#include <fstream>
#include <iostream>
#include <sstream>
#include <stdexcept>
#include <string>
#include <vector>

struct Contagem {
    long linhas = 0;
    long palavras = 0;
    long caracteres = 0;

    Contagem& operator+=(const Contagem& outra) {
        linhas += outra.linhas;
        palavras += outra.palavras;
        caracteres += outra.caracteres;
        return *this;
    }
};

class ErroAbertura : public std::runtime_error {
public:
    using std::runtime_error::runtime_error;
};

class ErroLeitura : public std::runtime_error {
public:
    using std::runtime_error::runtime_error;
};

class ErroMarcador : public std::runtime_error {
public:
    ErroMarcador(const std::string& nome, long linha)
        : std::runtime_error(nome), linha(linha) {}
    long linha;
};

// Abre o arquivo no construtor e fecha no destrutor
class ArquivoTexto {
public:
    ArquivoTexto(const std::string& nome, bool trace)
        : fluxo_(nome), nome_(nome), trace_(trace) {
        if (!fluxo_.is_open())
            throw ErroAbertura(nome_);
        if (trace_)
            std::cout << "[trace] recurso adquirido: " << nome_ << '\n';
    }

    // quem fecha o arquivo é o destrutor do ifstream, aqui só mostra o trace
    ~ArquivoTexto() {
        if (trace_)
            std::cout << "[trace] recurso liberado: " << nome_ << '\n';
    }

    ArquivoTexto(const ArquivoTexto&) = delete;
    ArquivoTexto& operator=(const ArquivoTexto&) = delete;

    bool proximaLinha(std::string& linha) {
        if (std::getline(fluxo_, linha)) {
            if (!linha.empty() && linha.back() == '\r')  // arquivo com CRLF
                linha.pop_back();
            return true;
        }
        if (fluxo_.bad())
            throw ErroLeitura(nome_);
        return false;
    }

private:
    std::ifstream fluxo_;
    std::string nome_;
    bool trace_;
};

long contarPalavras(const std::string& linha) {
    std::istringstream entrada(linha);
    std::string palavra;
    long total = 0;
    while (entrada >> palavra)
        total++;
    return total;
}

// conta só os bytes que iniciam um caractere UTF-8 (pula os 10xxxxxx)
long contarCaracteres(const std::string& linha) {
    long total = 0;
    for (unsigned char c : linha)
        if ((c & 0xC0) != 0x80)
            total++;
    return total;
}

Contagem processar(const std::string& nome, bool trace) {
    ArquivoTexto arquivo(nome, trace);
    Contagem c;
    std::string linha;
    long numeroLinha = 0;

    while (arquivo.proximaLinha(linha)) {
        numeroLinha++;
        if (linha.find("#ERRO#") != std::string::npos)
            throw ErroMarcador(nome, numeroLinha);
        c.linhas++;
        c.palavras += contarPalavras(linha);
        c.caracteres += contarCaracteres(linha);
    }
    return c;
}  // arquivo é destruído (e fechado) aqui, saindo normal ou por exceção

void imprimirContagem(const Contagem& c) {
    std::cout << "  linhas: " << c.linhas << '\n'
              << "  palavras: " << c.palavras << '\n'
              << "  caracteres: " << c.caracteres << '\n';
}

int main(int argc, char* argv[]) {
    std::vector<std::string> nomes(argv + 1, argv + argc);

    bool trace = false;
    if (!nomes.empty() && nomes[0] == "--trace") {
        trace = true;
        nomes.erase(nomes.begin());
    }
    if (nomes.empty()) {
        std::cout << "uso: contador [--trace] <arquivo1> [arquivo2 ...]\n";
        return 2;
    }

    Contagem totais;
    int sucessos = 0, erros = 0;

    for (const std::string& nome : nomes) {
        try {
            Contagem c = processar(nome, trace);
            std::cout << "arquivo: " << nome << '\n';
            imprimirContagem(c);
            totais += c;
            sucessos++;
        } catch (const ErroAbertura&) {
            erros++;
            std::cout << "ERRO [abertura] " << nome
                      << ": nao foi possivel abrir o arquivo\n";
        } catch (const ErroLeitura&) {
            erros++;
            std::cout << "ERRO [leitura] " << nome << ": falha durante a leitura\n";
        } catch (const ErroMarcador& e) {
            erros++;
            std::cout << "ERRO [marcador] " << nome
                      << ": sequencia #ERRO# encontrada na linha " << e.linha
                      << "; processamento interrompido\n";
        }
    }

    std::cout << "== totais ==\n"
              << "  arquivos com sucesso: " << sucessos << '\n'
              << "  arquivos com erro: " << erros << '\n';
    imprimirContagem(totais);

    return erros == 0 ? 0 : 1;
}
