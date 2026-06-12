/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository class for <code>PetType</code> domain objects.
 */
public interface PetTypeRepository extends Repository<PetType, Integer> {

	/**
	 * Retrieve all {@link PetType}s from the data store.
	 * @return a list of {@link PetType}s
	 */
	@Query("SELECT ptype FROM PetType ptype ORDER BY ptype.name")
	@Transactional(readOnly = true)
	List<PetType> findAll();

	/**
	 * Retrieve a {@link PetType} from the data store by id.
	 * @param id the id to search for
	 * @return the {@link PetType} if found
	 */
	@Transactional(readOnly = true)
	PetType findById(Integer id);

	/**
	 * Save a {@link PetType} to the data store, either inserting or updating it.
	 * @param petType the {@link PetType} to save
	 */
	void save(PetType petType);

	/**
	 * Delete a {@link PetType} from the data store.
	 * @param petType the {@link PetType} to delete
	 */
	void delete(PetType petType);

	/**
	 * Count the number of pets that use a given pet type.
	 * @param typeId the pet type id
	 * @return the count of pets with this type
	 */
	@Query("SELECT COUNT(p) FROM Pet p WHERE p.type.id = :typeId")
	@Transactional(readOnly = true)
	int countPetsByTypeId(@Param("typeId") Integer typeId);

}
