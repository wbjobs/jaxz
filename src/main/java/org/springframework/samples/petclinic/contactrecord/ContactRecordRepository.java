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
package org.springframework.samples.petclinic.contactrecord;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.data.repository.Repository;
import org.springframework.samples.petclinic.model.BaseEntity;

/**
 * Repository class for <code>ContactRecord</code> domain objects.
 */
public interface ContactRecordRepository extends Repository<ContactRecord, Integer> {

	/**
	 * Save a <code>ContactRecord</code> to the data store, either inserting or updating
	 * it.
	 * @param record the <code>ContactRecord</code> to save
	 * @see BaseEntity#isNew
	 */
	void save(ContactRecord record) throws DataAccessException;

	List<ContactRecord> findByOwnerIdOrderByDateDesc(Integer ownerId);

	void deleteById(Integer id) throws DataAccessException;

}
