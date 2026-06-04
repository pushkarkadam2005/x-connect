package com.codingshuttle.linkedInProject.ConnectionsService.service;

import com.codingshuttle.linkedInProject.ConnectionsService.entity.Person;
import com.codingshuttle.linkedInProject.ConnectionsService.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;

    public void createPerson(Long userId, String name) {
        personRepository.findByUserId(userId).ifPresentOrElse(
            person -> {
                person.setName(name);
                personRepository.save(person);
                log.info("Person with userId {} already exists, updated name to: {}", userId, name);
            },
            () -> {
                Person person = Person.builder().name(name).userId(userId).build();
                personRepository.save(person);
                log.info("Successfully created new Person with userId: {}", userId);
            }
        );
    }

}
