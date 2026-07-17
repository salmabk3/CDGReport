<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Utilisateur extends Model
{
    protected $table = 'utilisateur';
    protected $primaryKey = 'id_utilisateur';
    public $timestamps = false;

    protected $fillable = [
        'username_ad',
        'nom',
        'prenom',
        'email',
        'type_utilisateur',
        'id_service',
    ];
}