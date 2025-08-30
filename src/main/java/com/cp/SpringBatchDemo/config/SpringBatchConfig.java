package com.cp.SpringBatchDemo.config;

import com.cp.SpringBatchDemo.entity.Patient;
import com.cp.SpringBatchDemo.repository.PatientRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
//@EnableBatchProcessing
public class SpringBatchConfig {

        @Autowired
        private PatientRepository patientRepository;

        @Bean
        public Job job(JobRepository jobRepository, Step step) {

            return new JobBuilder("importPatients",jobRepository)
                    .start(step).build();
        }

        @Bean
        public Step step(JobRepository jobRepository, PlatformTransactionManager transactionManager) {

            return new StepBuilder("csv-import-step", jobRepository)
                    .<Patient, Patient>chunk(10, transactionManager)
                    .reader(reader())
                    .processor(processor())
                    .writer(writer())
                    .build();

        }

        @Bean
        public FlatFileItemReader<Patient> reader() {

            return new FlatFileItemReaderBuilder<Patient>()
                    .name("patientReader")
                    .resource(new ClassPathResource("patients.csv"))
                    .linesToSkip(1)
                    .lineMapper(lineMapper())
                    .targetType(Patient.class)
                    .build();
        }

        private LineMapper<Patient> lineMapper() {

            DefaultLineMapper<Patient> lineMapper = new DefaultLineMapper<>();

            DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();

            lineTokenizer.setDelimiter(",");
            lineTokenizer.setStrict(false);
            lineTokenizer.setNames("id", "patientId", "firstName", "lastName", "gender", "bloodGroup", "phone", "disease");

            BeanWrapperFieldSetMapper<Patient> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
            fieldSetMapper.setTargetType(Patient.class);

            lineMapper.setLineTokenizer(lineTokenizer);
            lineMapper.setFieldSetMapper(fieldSetMapper);

            return lineMapper;
        }

        @Bean
        public PatientProcessor processor() {
            return new PatientProcessor();
        }

        @Bean
        public RepositoryItemWriter<Patient> writer() {
            RepositoryItemWriter<Patient> itemWriter = new RepositoryItemWriter<>();
            itemWriter.setRepository(patientRepository);
            itemWriter.setMethodName("save");

            return itemWriter;
        }

}
