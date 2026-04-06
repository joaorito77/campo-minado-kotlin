import java.io.File
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min



fun obtemCoordenadas(coordenadas: String?): Pair<Int, Int>? {
    if (coordenadas == null || coordenadas.length < 2) return null

    val parteLinha = coordenadas.takeWhile { it.isDigit() }
    val parteColuna = coordenadas.drop(parteLinha.length)

    if (parteLinha.isEmpty() || parteColuna.length != 1) return null

    val letraColuna = parteColuna[0].uppercaseChar()
    if (letraColuna !in 'A'..'Z') return null

    val linha = parteLinha.toIntOrNull()?.minus(1) ?: return null
    val coluna = letraColuna - 'A'

    return Pair(linha, coluna)
}


fun validaCoordenadasDentroTerreno(coordenadas: Pair<Int, Int>, numLinhas: Int, numColunas: Int): Boolean {

    val linha = coordenadas.first
    val coluna = coordenadas.second

    if (linha < 0 || linha >= numLinhas) return false
    if (coluna < 0 || coluna >= numColunas) return false

    return true
}


fun validaMovimentoJogador(origem: Pair<Int, Int>, destino: Pair<Int, Int>): Boolean {
    val diferencaLinha = (destino.first - origem.first)
    val diferencaColuna = abs(destino.second - origem.second)



    if (diferencaLinha == 0 && diferencaColuna == 0) return false // nao pode estar parado
    if (diferencaColuna > 0 && diferencaLinha > 2 || diferencaLinha < 1) return false


    return true
}

fun quadradoAVoltaDoPonto(
    linha: Int,
    coluna: Int,
    numLinhas: Int,
    numColunas: Int
): Pair<Pair<Int, Int>, Pair<Int, Int>> {
    val linhaInicial = max(0, linha - 1)
    val colunaInicial = max(0, coluna - 1)

    val linhaFinal = min(numLinhas - 1, linha + 1)
    val colunaFinal = min(numColunas - 1, coluna + 1)

    return Pair(Pair(linhaInicial, colunaInicial), Pair(linhaFinal, colunaFinal))

}


fun contaMinasPerto(terreno: Array<Array<Pair<String, Boolean>>>, linha: Int, coluna: Int): Int {
    val limites = quadradoAVoltaDoPonto(linha, coluna, terreno.size, terreno[0].size)
    val inicio = limites.first
    val fim = limites.second

    var contador = 0

    var linhaAtual = inicio.first
    while (linhaAtual <= fim.first) {
        var colunaAtual = inicio.second
        while (colunaAtual <= fim.second) {
            if (terreno[linhaAtual][colunaAtual].first == "*") contador++
            colunaAtual++
        }
        linhaAtual++
    }

    return contador
}

fun geraMatrizTerreno(
    terreno: Array<Array<Pair<String, Boolean>>>,
    esconde: Boolean,
    preenche: Boolean
): Array<Array<Pair<String, Boolean>>> {
    if (preenche) preencheNumMinasNoTerreno(terreno)
    if (esconde) escondeMatriz(terreno)
    return terreno
}

fun geraMatrizTerreno(numLinhas: Int, numColunas: Int, numMinas: Int): Array<Array<Pair<String, Boolean>>> {
    val terreno = Array(numLinhas) { Array(numColunas) { Pair(" ", false) } }

    terreno[0][0] = Pair("J", true)
    terreno[numLinhas - 1][numColunas - 1] = Pair("f", true)


    var minasColocadas = 0
    while (minasColocadas < numMinas) {
        val linhaAleatoria = (Math.random() * numLinhas).toInt()
        val colunaAleatoria = (Math.random() * numColunas).toInt()

        if (terreno[linhaAleatoria][colunaAleatoria].first == " ") {
            terreno[linhaAleatoria][colunaAleatoria] = Pair("*", false)
            minasColocadas++
        }
    }

    return terreno
}

fun escondeMatriz(terreno: Array<Array<Pair<String, Boolean>>>) {
    var linhaAtual = 0
    while (linhaAtual < terreno.size) {
        var colunaAtual = 0
        while (colunaAtual < terreno[linhaAtual].size) {
            val valor = terreno[linhaAtual][colunaAtual].first
            terreno[linhaAtual][colunaAtual] = Pair(valor, valor == "J" || valor == "f")

            colunaAtual++
        }
        linhaAtual++
    }
}

fun revelaMatriz(terreno: Array<Array<Pair<String, Boolean>>>, linha: Int, coluna: Int) {

    val limites = quadradoAVoltaDoPonto(linha, coluna, terreno.size, terreno[0].size)

    var linhaAtual = limites.first.first
    while (linhaAtual <= limites.second.first) {

        var colunaAtual = limites.first.second
        while (colunaAtual <= limites.second.second) {

            val valorCelula = terreno[linhaAtual][colunaAtual].first


            if (valorCelula != "*" && valorCelula != "f") {
                terreno[linhaAtual][colunaAtual] = Pair(valorCelula, true)
            }

            colunaAtual++
        }
        linhaAtual++
    }
}

fun preencheNumMinasNoTerreno(terreno: Array<Array<Pair<String, Boolean>>>) {
    var linhaAtual = 0
    while (linhaAtual < terreno.size) { // Percorrer matriz
        var colunaAtual = 0
        while (colunaAtual < terreno[linhaAtual].size) {

            val valor = terreno[linhaAtual][colunaAtual].first // Conteudo da célula atual

            if (valor == " ") {
                val minas = contaMinasPerto(terreno, linhaAtual, colunaAtual)
                terreno[linhaAtual][colunaAtual] = Pair(minas.toString(), false)
            }

            colunaAtual++
        }
        linhaAtual++
    }
}


fun celulaTemNumeroMinasVisivel(
    terreno: Array<Array<Pair<String, Boolean>>>,
    linha: Int,
    coluna: Int,
    numeroMinas: Int = 0
): Boolean {

    if (linha !in terreno.indices || coluna !in terreno[linha].indices) return false

    val valor = terreno[linha][coluna].first
    val visivel = terreno[linha][coluna].second

    if (!valor.all { it.isDigit() }) return false

    if (numeroMinas != 0 && valor.toInt() != numeroMinas) return false

    return visivel
}

fun celulaTemNumero(terreno: Array<Array<Pair<String, Boolean>>>, linha: Int, coluna: Int): Boolean {
    val valor = terreno[linha][coluna].first
    return valor.all { it.isDigit() }
}


fun lerFicheiroJogo(
    nomeFicheiro: String,
    numLinhas: Int,
    numColunas: Int
): Array<Array<Pair<String, Boolean>>>? {

    if (numLinhas <= 0 || numColunas <= 0) return null

    val linhasDoFicheiro: List<String>
    try {
        linhasDoFicheiro = java.io.File(nomeFicheiro).readLines()
    } catch (e: Exception) {
        return null
    }

    if (linhasDoFicheiro.size != numLinhas) return null

    val terreno = Array(numLinhas) {
        Array(numColunas) { Pair(" ", false) }
    }

    var encontrouJ = false
    var encontrouF = false

    var linhaAtual = 0
    while (linhaAtual < numLinhas) {

        val linhaTexto = linhasDoFicheiro[linhaAtual]

        var virgulas = 0
        var pos = 0
        while (pos < linhaTexto.length) {
            if (linhaTexto[pos] == ',') virgulas++
            pos++
        }

        if (virgulas != numColunas - 1) return null

        var colunaAtual = 0
        var inicio = 0
        var indice = 0

        while (indice <= linhaTexto.length) {

            if (indice == linhaTexto.length || linhaTexto[indice] == ',') { //

                val texto = linhaTexto.substring(inicio, indice).trim()

                val valor = when (texto) {
                    "J", "j" -> {
                        encontrouJ = true
                        "J"
                    }

                    "F", "f" -> {
                        encontrouF = true
                        "f"
                    }

                    "*" -> "*"
                    "" -> " "
                    else -> return null
                }

                val visivel = valor == "J" || valor == "f" //
                terreno[linhaAtual][colunaAtual] = Pair(valor, visivel)

                colunaAtual++
                inicio = indice + 1
            }

            indice++
        }

        if(!encontrouJ || !encontrouF) return null
        if (colunaAtual != numColunas) return null

        linhaAtual++
    }

    return terreno
}


fun validaTerreno(terreno: Array<Array<Pair<String, Boolean>>>): Boolean {

    if (terreno.isEmpty()) return false

    val numLinhas = terreno.size
    val numColunas = terreno[0].size
    if (numColunas == 0) return false

    var contaJ = 0
    var contaf = 0

    var linhaAtual = 0
    while (linhaAtual < numLinhas) {

        if (terreno[linhaAtual].size != numColunas) return false

        var colunaAtual = 0
        while (colunaAtual < numColunas) {

            val valor = terreno[linhaAtual][colunaAtual].first

            val valido = valor == "J" ||
                    valor == "f" ||
                    valor == "*" ||
                    valor == " " ||
                    valor.all { it.isDigit() }

            if (!valido) return false

            if (valor == "J") contaJ++
            if (valor == "f") contaf++

            colunaAtual++
        }

        linhaAtual++
    }

    if (contaJ != 1 || contaf != 1) return false

    if (terreno[0][0].first != "J") return false
    if (terreno[numLinhas - 1][numColunas - 1].first != "f") return false

    return true
}


fun validaTerreno(
    terreno: Array<Array<Pair<String, Boolean>>>,
    numLinhas: Int,
    numColunas: Int
): Boolean {

    if (terreno.size != numLinhas) return false
    if (terreno[0].size != numColunas) return false

    return validaTerreno(terreno)
}


fun criaMenu(): String {
    return "\nBem vindo ao Campo DEISIado\n\n1 - Novo Jogo\n2 - Ler Jogo\n0 - Sair\n"
}

fun validaNome(nome: String, tamanhoMinimo: Int = 3): Boolean {
    if (nome.isBlank()) {
        return false
    }
    if (nome.length < tamanhoMinimo) {
        return false
    }

    var posicao = 0
    val tamanho = nome.length

    while (posicao < tamanho && nome[posicao] == ' ') {
        posicao++
    }
    if (posicao >= tamanho) {
        return false
    }

    val primeiraLetraPrimeiroNome = nome[posicao]
    val primeiraLetraMinuscula = primeiraLetraPrimeiroNome in 'a'..'z'
    if (primeiraLetraMinuscula) {
        return false
    }

    posicao++

    while (posicao < tamanho && nome[posicao] != ' ') {
        val caractereAtual = nome[posicao]
        val letraMaiuscula = caractereAtual in 'A'..'Z'
        val letraMinuscula = caractereAtual in 'a'..'z'

        if (!letraMinuscula && !letraMaiuscula) {
            return false
        }
        posicao++
    }

    while (posicao < tamanho && nome[posicao] == ' ') {
        posicao++
    }
    if (posicao >= tamanho) {
        return false
    }

    val primeiraLetraSegundoNome = nome[posicao]
    if (primeiraLetraSegundoNome !in 'A'..'Z') {
        return false
    }
    posicao++

    while (posicao < tamanho) {
        val caractereAtual = nome[posicao]

        val maiuscula = caractereAtual in 'A'..'Z'
        val minuscula = caractereAtual in 'a'..'z'
        val espaco = caractereAtual == ' '

        if (!maiuscula && !minuscula && !espaco) {
            return false
        }
        posicao++
    }
    return true
}

fun validaNumeroDeMinas(linhas: Int, colunas: Int, numMinas: Int): Boolean {
    if (linhas <= 0 || colunas <= 0) return false
    if (numMinas <= 0) return false

    val maxMinas = (linhas * colunas) - 2
    return numMinas <= maxMinas
}


fun calculaNumeroDeMinas(linhas: Int, colunas: Int): Int {
    val totalEspacos = (linhas * colunas) - 2
    return if (totalEspacos == 1) {
        1
    } else if (totalEspacos in 2..5) {
        2
    } else if (totalEspacos in 6..10) {
        3
    } else if (totalEspacos in 11..20) {
        6
    } else if (totalEspacos in 21..50) {
        10
    } else {
        15
    }
}


fun criaLegenda(colunas: Int): String {
    if (colunas !in 0..26) return ""
    var resultado = ""
    var indice = 0
    while (indice < colunas) {
        resultado += ('A' + indice)
        if (indice < colunas - 1) resultado += "___" // 3 espaços
        indice++
    }
    return resultado
}

fun criaTerreno(linhas: Int, colunas: Int, numMinas: Int, mostraLegenda: Boolean = true): String {
    val terreno = geraMatrizTerreno(linhas, colunas, numMinas)
    preencheNumMinasNoTerreno(terreno)
    escondeMatriz(terreno)
    return criaTerreno(terreno, mostraLegenda, false)
}

fun criaTerreno(
    terreno: Array<Array<Pair<String, Boolean>>>,
    mostraLegenda: Boolean = true,
    mostraTudo: Boolean = false
): String {

    val numeroLinhas = terreno.size
    val numeroColunas = terreno[0].size
    val separador = "---" + "+---".repeat(numeroColunas - 1)
    var resultado = ""

    // Cabeçalho
    if (mostraLegenda) {
        resultado += "    " + criaLegenda(numeroColunas) + "    \n"
    }

    var linhaAtual = 0
    while (linhaAtual < numeroLinhas) {

        // Número da linha ou espaço
        if (mostraLegenda) {
            resultado += " ${linhaAtual + 1}  "
        } else {
            resultado += " "
        }

        // Células
        var colunaAtual = 0
        while (colunaAtual < numeroColunas) {
            val celula = terreno[linhaAtual][colunaAtual]
            val mostrar = if (mostraTudo) {
                celula.first
            } else if (celula.second) {
                celula.first
            } else {
                " "
            }

            resultado += mostrar
            if (colunaAtual < numeroColunas - 1) resultado += " | " //
            colunaAtual++
        }

        // Espaços finais da linha
        if (mostraLegenda) {
            resultado += "    "
        } else {
            resultado += " "
        }

        // Separador horizontal
        if (linhaAtual < numeroLinhas - 1) {
            resultado += "\n"
            if (mostraLegenda) {
                resultado += "   $separador   \n"
            } else {
                resultado += "$separador\n"
            }
        }

        linhaAtual++
    }

    if (mostraLegenda && !resultado.endsWith("\n")) {
        resultado += "\n"
    }

    return resultado
}
fun leNome(respostaInvalida: String): String {
    var nome: String
    do {
        println("Introduz o nome do jogador")
        nome = readln() ?: ""
        if (!validaNome(nome)) println(respostaInvalida)
    } while (!validaNome(nome))
    return nome
}

fun leLegenda(respostaInvalida: String): Boolean {
    var resposta: String?
    do {
        println("Mostrar legenda (s/n)?")
        resposta = readln()?.lowercase()
        if (resposta != "s" && resposta != "n") println(respostaInvalida)
    } while (resposta != "s" && resposta != "n")
    return resposta == "s"
}

fun leDimensoes(respostaInvalida: String): Pair<Int, Int> {
    var linhas: Int
    do {
        println("Quantas linhas?")
        linhas = readln()?.toIntOrNull() ?: -1
        if (linhas <= 0) println(respostaInvalida)
    } while (linhas <= 0)

    var colunas: Int
    do {
        println("Quantas colunas?")
        colunas = readln()?.toIntOrNull() ?: -1
        if (colunas <= 0) println(respostaInvalida)
    } while (colunas <= 0)

    return Pair(linhas, colunas)
}


fun executaNovoJogo(respostaInvalida: String): Boolean {

    val nome = leNome(respostaInvalida)
    val mostraLegenda = leLegenda(respostaInvalida)
    val (linhas, colunas) = leDimensoes(respostaInvalida)


    var numMinas: Int
    do {
        println("Quantas minas (ou enter para o valor por omissao)?")
        val input = readln()
        if (input.isBlank()) {
            numMinas = calculaNumeroDeMinas(linhas, colunas)
        } else {
            numMinas = input.toIntOrNull() ?: -1
        }
        if (!input.isBlank() && !validaNumeroDeMinas(linhas, colunas, numMinas)) {
            println(respostaInvalida)
        }
    } while (!validaNumeroDeMinas(linhas, colunas, numMinas))

    val terreno = geraMatrizTerreno(linhas, colunas, numMinas)
    preencheNumMinasNoTerreno(terreno)
    escondeMatriz(terreno)

    var posicaoJogador = Pair(0, 0)
    val sair = false
    var celulaDebaixoDoJogador = Pair(" ", true)


    println(criaTerreno(terreno, mostraLegenda))

    while (!sair) {
        println("Introduz a celula destino (ex: 2D)")
        val comando = readln() ?: ""

        if (comando.lowercase() == "sair") {
            return true
        } else {
            val coords = obtemCoordenadas(comando)

            if (coords == null ||
                !validaCoordenadasDentroTerreno(coords, linhas, colunas) ||
                !validaMovimentoJogador(posicaoJogador, coords)
            ) {
                println("Movimento invalido.")
            } else {

                terreno[posicaoJogador.first][posicaoJogador.second] = celulaDebaixoDoJogador

                // atualizar posição
                posicaoJogador = coords
                val novaLinha = coords.first
                val novaColuna = coords.second

                // guardar o conteúdo ORIGINAL da célula destino
                celulaDebaixoDoJogador = terreno[novaLinha][novaColuna]
                val valorDestino = celulaDebaixoDoJogador.first

                // decidir e aplicar revelação/esconder
                val minasAoRedor = contaMinasPerto(terreno, novaLinha, novaColuna)
                if (valorDestino == " " && minasAoRedor == 0) {

                    revelaMatriz(terreno, novaLinha, novaColuna)
                } else if (valorDestino.all { it.isDigit() }) {

                    escondeMatriz(terreno)
                }

                // colocar o jogador no destino
                terreno[novaLinha][novaColuna] = Pair("J", true)
            }
        }


        if (!sair) {
            println(criaTerreno(terreno, mostraLegenda))
        }
    }
    return false
}

fun executaLerJogo(respostaInvalida: String): Boolean {

    val nome = leNome(respostaInvalida)
    val mostraLegenda = leLegenda(respostaInvalida)
    val (linhas, colunas) = leDimensoes(respostaInvalida)

    println("Qual o ficheiro de jogo a carregar?")
    val nomeFicheiro = readln() ?: ""

    val terreno = lerFicheiroJogo(nomeFicheiro, linhas, colunas)

    if (terreno == null || !validaTerreno(terreno, linhas, colunas)) {
        println(respostaInvalida)
        return false
    }

    preencheNumMinasNoTerreno(terreno)
    escondeMatriz(terreno)
    revelaMatriz(terreno, 0, 0)

    var posicaoJogador = Pair(0, 0)
    val sair = false

    val minasAoRedorInicio = contaMinasPerto(terreno, 0, 0)
    var celulaDebaixoDoJogador = if (minasAoRedorInicio > 0) {
        Pair(minasAoRedorInicio.toString(), false)
    } else {
        Pair(" ", false)
    }


    println(criaTerreno(terreno, mostraLegenda))


    while (!sair) {
        println("Introduz a celula destino (ex: 2D)")
        val comando = readln() ?: ""

        if (comando.lowercase() == "sair") {
            return true
        } else {
            val coordenadasDestino = obtemCoordenadas(comando)
            if (coordenadasDestino == null ||
                !validaCoordenadasDentroTerreno(coordenadasDestino, linhas, colunas) ||
                !validaMovimentoJogador(posicaoJogador, coordenadasDestino)
            ) {
                println("Movimento invalido.")
            } else {
                // Guardar posição anterior do jogador
                val linhaAnterior = posicaoJogador.first
                val colunaAnterior = posicaoJogador.second


                terreno[linhaAnterior][colunaAnterior] = celulaDebaixoDoJogador


                val novaLinha = coordenadasDestino.first
                val novaColuna = coordenadasDestino.second


                celulaDebaixoDoJogador = terreno[novaLinha][novaColuna]
                val valorDestino = celulaDebaixoDoJogador.first


                if (valorDestino == "f") {

                    terreno[linhaAnterior][colunaAnterior] = Pair("J", true)


                    escondeMatriz(terreno)


                    println(criaTerreno(terreno, mostraLegenda, true))

                    println("Ganhaste o jogo!")


                    return false

                } else {

                    escondeMatriz(terreno)


                    val destinoInterior =
                        novaLinha != 0 && novaLinha != linhas - 1 &&
                                novaColuna != 0 && novaColuna != colunas - 1


                    val deveRevelar =
                        (destinoInterior && valorDestino != "*" && valorDestino != "f") ||
                                (novaLinha == linhas - 1 && valorDestino != "*" && valorDestino != "f" && valorDestino == " ")



                    if (deveRevelar) {
                        revelaMatriz(terreno, novaLinha, novaColuna)
                    }


                    posicaoJogador = coordenadasDestino
                    terreno[novaLinha][novaColuna] = Pair("J", true)


                    println(criaTerreno(terreno, mostraLegenda))
                }
            }
        }


    }

    return true
}

fun main() {
    print(validaMovimentoJogador(Pair(4,4), Pair(3,4)))
    val respostaInvalida = "Resposta invalida."

    while (true) {
        println(criaMenu())

        val opcao = readln()?.toIntOrNull()

        when (opcao) {
            1 -> {
                val querSair = executaNovoJogo(respostaInvalida)
                if (querSair) return
            }
            2 -> {
                val querSair = executaLerJogo(respostaInvalida)
                if (querSair) return
            }
            0 -> return
            else -> println(respostaInvalida)
        }
    }
}

