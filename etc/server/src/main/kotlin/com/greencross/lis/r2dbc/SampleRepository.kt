package com.greencross.lis.r2dbc

import org.springframework.data.repository.reactive.ReactiveCrudRepository

interface SampleRepository : ReactiveCrudRepository<Sample, Long>