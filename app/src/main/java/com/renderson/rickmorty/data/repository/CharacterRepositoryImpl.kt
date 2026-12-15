package com.renderson.rickmorty.data.repository

import com.renderson.rickmorty.core.common.AppError
import com.renderson.rickmorty.core.common.AppResult
import com.renderson.rickmorty.core.common.Clock
import com.renderson.rickmorty.core.network.safeCall
import com.renderson.rickmorty.data.local.dao.CharacterCacheDao
import com.renderson.rickmorty.data.local.dao.FavoriteDao
import com.renderson.rickmorty.data.local.entity.CachedListEntity
import com.renderson.rickmorty.data.mapper.toCachedEntities
import com.renderson.rickmorty.data.mapper.toDomain
import com.renderson.rickmorty.data.remote.CharacterRemoteDataSource
import com.renderson.rickmorty.domain.model.Character
import com.renderson.rickmorty.domain.model.CharacterPage
import com.renderson.rickmorty.domain.model.CharacterStatus
import com.renderson.rickmorty.domain.repository.CharacterRepository
import javax.inject.Inject

/**
 * A rede é a fonte principal. Cada página recebida é gravada no cache; se a primeira página
 * falhar, devolve a lista salva para a mesma busca/filtro, marcada com [CharacterPage.staleBecause].
 * O detalhe sem rede usa o personagem do cache ou dos favoritos.
 */
class CharacterRepositoryImpl @Inject constructor(
    private val remote: CharacterRemoteDataSource,
    private val cacheDao: CharacterCacheDao,
    private val favoriteDao: FavoriteDao,
    private val clock: Clock,
) : CharacterRepository {

    override suspend fun getCharacters(
        page: Int,
        name: String?,
        status: CharacterStatus?,
    ): AppResult<CharacterPage> {
        val listKey = listKey(name, status)
        val result = safeCall {
            remote.getCharacters(page = page, name = name, status = status?.apiValue).toDomain()
        }
        return when (result) {
            is AppResult.Success -> result.also { save(listKey, page, it.data) }
            // Só a primeira página tem alternativa: as seguintes dependem da rede.
            is AppResult.Failure -> {
                val cached = if (page == FIRST_PAGE) cachedPage(listKey, result.error) else null
                cached?.let { AppResult.Success(it) } ?: result
            }
        }
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> {
        val result = safeCall { remote.getCharacter(id).toDomain() }
        if (result is AppResult.Success) return result
        val saved = cacheDao.findCharacter(id)?.toDomain() ?: favoriteDao.getById(id)?.toDomain()
        return saved?.let { AppResult.Success(it) } ?: result
    }

    private suspend fun save(listKey: String, page: Int, data: CharacterPage) {
        // Busca sem resultado não substitui o que já está salvo.
        if (data.characters.isEmpty()) return
        val list = CachedListEntity(
            listKey = listKey,
            nextPage = data.nextPage,
            totalCount = data.totalCount,
            updatedAt = clock.now(),
        )
        val characters = data.characters.toCachedEntities(listKey)
        if (page == FIRST_PAGE) {
            cacheDao.replaceList(list, characters, keep = MAX_CACHED_LISTS)
        } else {
            cacheDao.appendPage(list, characters)
        }
    }

    private suspend fun cachedPage(listKey: String, error: AppError): CharacterPage? {
        val list = cacheDao.getList(listKey) ?: return null
        val characters = cacheDao.getCharacters(listKey).map { it.toDomain() }.distinctBy { it.id }
        if (characters.isEmpty()) return null
        return CharacterPage(
            characters = characters,
            // Sem rede não há como continuar a paginação; o retry recarrega da primeira página.
            nextPage = null,
            totalCount = list.totalCount,
            staleBecause = error,
        )
    }

    companion object {
        private const val FIRST_PAGE = 1

        /** Listas (combinações de busca + filtro) guardadas no cache. */
        const val MAX_CACHED_LISTS = 5

        /** A busca da API ignora maiúsculas e espaços nas pontas, então a chave também. */
        fun listKey(name: String?, status: CharacterStatus?): String =
            "${name?.trim()?.lowercase().orEmpty()}|${status?.name.orEmpty()}"
    }
}
