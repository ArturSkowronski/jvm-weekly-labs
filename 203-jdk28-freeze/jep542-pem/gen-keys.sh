#!/bin/sh
# Throwaway EC key and self-signed certificate for Pem.java / OldWay.java / Diff.java.
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out key-openssl.pem
openssl pkey -in key-openssl.pem -pubout -out pub-openssl.pem
openssl req -new -x509 -key key-openssl.pem -subj "/CN=jvm-weekly-lab" -days 1 -out cert-openssl.pem
